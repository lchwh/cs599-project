package com.rag.agent;

import com.rag.document.DocumentStore;
import com.rag.document.EmbeddingService;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.output.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class AgentTools {

    private static final Logger log = LoggerFactory.getLogger(AgentTools.class);

    private final EmbeddingService embeddingService;
    private final DocumentStore documentStore;
    private final OpenAiChatModel chatModel;
    private final ToolCallListener toolCallListener;
    private final List<FeedbackRecord> feedbackStore = new ArrayList<>();

    public AgentTools(EmbeddingService embeddingService,
            DocumentStore documentStore,
            OpenAiChatModel chatModel,
            ToolCallListener toolCallListener) {
        this.embeddingService = embeddingService;
        this.documentStore = documentStore;
        this.chatModel = chatModel;
        this.toolCallListener = toolCallListener;
    }

    private String truncate(String s, int max) {
        if (s == null)
            return "";
        return s.length() <= max ? s : s.substring(0, max) + "...";
    }

    @Tool("搜索已上传的文档知识库，返回与查询相关的文档片段（含来源文档名）")
    public String searchKnowledgeBase(String query) {
        toolCallListener.publish(new ToolCallEvent("start", "search_knowledge", truncate(query, 100), null));
        List<TextSegment> segments = embeddingService.search(query, 8);
        String result;
        if (segments.isEmpty()) {
            result = "未找到相关文档内容。";
        } else {
            result = segments.stream()
                    .map(seg -> {
                        String source = seg.metadata() != null
                                ? seg.metadata().getString("source")
                                : null;
                        String prefix = (source != null && !source.isEmpty())
                                ? "[来源: " + source + "] "
                                : "";
                        return prefix + seg.text();
                    })
                    .collect(Collectors.joining("\n---\n"));
        }
        toolCallListener
                .publish(new ToolCallEvent("end", "search_knowledge", truncate(query, 100), truncate(result, 200)));
        return result;
    }

    @Tool("执行简单算术运算，支持 + - * / 和括号，例如 '2+3*4'")
    public String calculator(String expression) {
        if (expression == null || expression.isBlank()) {
            return "计算错误: 表达式为空。仅支持 + - * / 和括号。";
        }
        try {
            double result = evaluate(expression.replaceAll("\\s+", ""));
            if (Double.isNaN(result) || Double.isInfinite(result)) {
                return "计算错误: 结果无效（可能是除以零）。仅支持 + - * / 和括号。";
            }
            if (result == Math.floor(result)) {
                return String.valueOf((long) result);
            }
            return String.valueOf(result);
        } catch (Exception e) {
            return "计算错误: " + e.getMessage() + "。仅支持 + - * / 和括号。";
        }
    }

    // ── Tool 3: 知识库统计 ──

    @Tool("获取知识库统计信息：文档数量、片段总数。当用户询问知识库状态、有多少文档时调用")
    public String knowledgeStats(String query) {
        toolCallListener.publish(new ToolCallEvent("start", "knowledge_stats", "", null));
        int docCount = documentStore.count();
        String stats = String.format("知识库状态：共 %d 个文档已上传", docCount);
        toolCallListener.publish(new ToolCallEvent("end", "knowledge_stats", "", truncate(stats, 200)));
        log.info("knowledgeStats called: {}", stats);
        return stats;
    }

    // ── Tool 4: 摘要生成 ──

    @Tool("将文本内容总结为结构化摘要，包含主题、关键要点。接收搜索到的文档内容作为输入")
    public String generateSummary(String content) {
        toolCallListener.publish(new ToolCallEvent("start", "generate_summary", truncate(content, 100), null));
        if (content == null || content.isBlank()) {
            toolCallListener.publish(new ToolCallEvent("end", "generate_summary", "", "输入为空"));
            return "摘要生成失败：输入内容为空。";
        }
        String prompt = "请将以下内容总结为简洁的结构化摘要，包含：主题、关键要点（最多5条）、结论。\n\n"
                + "内容：\n" + content + "\n\n摘要：";
        try {
            Response<AiMessage> response = chatModel.generate(UserMessage.from(prompt));
            String summary = response.content().text();
            toolCallListener.publish(
                    new ToolCallEvent("end", "generate_summary", truncate(content, 100), truncate(summary, 200)));
            log.info("generateSummary: {} chars input -> {} chars output",
                    content.length(), summary.length());
            return summary;
        } catch (Exception e) {
            log.error("generateSummary failed", e);
            toolCallListener.publish(new ToolCallEvent("end", "generate_summary", "", "生成失败"));
            return "摘要生成失败，请稍后重试。";
        }
    }

    // ── Tool 5: 答案反馈 ──

    @Tool("记录用户对回答的反馈：正面(点赞)或负面(点踩)，用于改进回答质量。当用户表示回答不满意、不准确、给赞或给踩时调用")
    public String submitFeedback(String feedbackInfo) {
        toolCallListener.publish(new ToolCallEvent("start", "submit_feedback", truncate(feedbackInfo, 100), null));
        if (feedbackInfo == null || feedbackInfo.isBlank()) {
            toolCallListener.publish(new ToolCallEvent("end", "submit_feedback", "", "内容为空"));
            return "反馈内容为空，请提供具体的反馈信息。";
        }
        // 推断反馈类型：负面优先，避免 "不准确" 被 "准确" 误判
        String type;
        String lower = feedbackInfo.toLowerCase();
        boolean isNegative = lower.contains("不准确") || lower.contains("不对")
                || lower.contains("错误") || lower.contains("差") || lower.contains("踩")
                || lower.contains("bad") || lower.contains("wrong");
        boolean isPositive = lower.contains("赞") || lower.contains("好")
                || lower.contains("good") || lower.contains("great") || lower.contains("顶")
                || (lower.contains("准确") && !lower.contains("不准确"));
        if (isNegative) {
            type = "negative";
        } else if (isPositive) {
            type = "positive";
        } else {
            type = "negative"; // 默认当负面处理
        }

        FeedbackRecord record = new FeedbackRecord(
                UUID.randomUUID().toString().substring(0, 8),
                feedbackInfo,
                type,
                LocalDateTime.now());
        feedbackStore.add(record);
        log.info("Feedback recorded [{}]: {}", type, feedbackInfo);
        String result = "感谢您的反馈（" + (type.equals("positive") ? "赞" : "踩")
                + "），我们会持续改进回答质量。共收到 " + feedbackStore.size() + " 条反馈。";
        toolCallListener.publish(
                new ToolCallEvent("end", "submit_feedback", truncate(feedbackInfo, 100), truncate(result, 200)));
        return result;
    }

    // ── 内部方法 ──

    /** 仅供测试/管理接口使用 */
    public List<FeedbackRecord> getFeedbackStore() {
        return new ArrayList<>(feedbackStore);
    }

    // ── 计算器解析逻辑 ──

    private double evaluate(String expr) {
        return parseAddSub(expr, new int[] { 0 });
    }

    private double parseAddSub(String expr, int[] idx) {
        double result = parseMulDiv(expr, idx);
        while (idx[0] < expr.length()) {
            char c = expr.charAt(idx[0]);
            if (c == '+') {
                idx[0]++;
                result += parseMulDiv(expr, idx);
            } else if (c == '-') {
                idx[0]++;
                result -= parseMulDiv(expr, idx);
            } else {
                break;
            }
        }
        return result;
    }

    private double parseMulDiv(String expr, int[] idx) {
        double result = parseAtom(expr, idx);
        while (idx[0] < expr.length()) {
            char c = expr.charAt(idx[0]);
            if (c == '*') {
                idx[0]++;
                result *= parseAtom(expr, idx);
            } else if (c == '/') {
                idx[0]++;
                result /= parseAtom(expr, idx);
            } else {
                break;
            }
        }
        return result;
    }

    private double parseAtom(String expr, int[] idx) {
        if (idx[0] >= expr.length())
            return 0;
        char c = expr.charAt(idx[0]);
        if (c == '(') {
            idx[0]++; // skip (
            double result = parseAddSub(expr, idx);
            idx[0]++; // skip )
            return result;
        }
        // parse number
        int start = idx[0];
        if (c == '-')
            idx[0]++;
        while (idx[0] < expr.length() &&
                (Character.isDigit(expr.charAt(idx[0])) || expr.charAt(idx[0]) == '.')) {
            idx[0]++;
        }
        return Double.parseDouble(expr.substring(start, idx[0]));
    }
}
