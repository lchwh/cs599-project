package com.rag.agent;

import com.rag.document.EmbeddingService;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.data.segment.TextSegment;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class AgentTools {

    private final EmbeddingService embeddingService;

    public AgentTools(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @Tool("搜索已上传的文档知识库，返回与查询相关的文档片段")
    public String searchKnowledgeBase(String query) {
        List<TextSegment> segments = embeddingService.search(query, 3);
        if (segments.isEmpty()) {
            return "未找到相关文档内容。";
        }
        return segments.stream()
                .map(TextSegment::text)
                .collect(Collectors.joining("\n---\n"));
    }

    @Tool("执行简单算术运算，支持 + - * / 和括号，例如 '2+3*4'")
    public String calculator(String expression) {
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

    private double evaluate(String expr) {
        return parseAddSub(expr, new int[]{0});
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
        if (idx[0] >= expr.length()) return 0;
        char c = expr.charAt(idx[0]);
        if (c == '(') {
            idx[0]++; // skip (
            double result = parseAddSub(expr, idx);
            idx[0]++; // skip )
            return result;
        }
        // parse number
        int start = idx[0];
        if (c == '-') idx[0]++;
        while (idx[0] < expr.length() &&
                (Character.isDigit(expr.charAt(idx[0])) || expr.charAt(idx[0]) == '.')) {
            idx[0]++;
        }
        return Double.parseDouble(expr.substring(start, idx[0]));
    }
}
