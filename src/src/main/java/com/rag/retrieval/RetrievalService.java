package com.rag.retrieval;

import com.rag.document.EmbeddingService;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.output.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RetrievalService {

    private static final Logger log = LoggerFactory.getLogger(RetrievalService.class);

    private static final String PROMPT_TEMPLATE = """
            你是一个学习助手，请根据以下参考资料回答用户的问题。
            如果参考资料中没有相关信息，请如实告知用户。

            参考资料：
            %s

            用户问题：%s

            回答：""";

    private final EmbeddingService embeddingService;
    private final OpenAiChatModel chatModel;
    private final int topK;

    public RetrievalService(EmbeddingService embeddingService,
                            OpenAiChatModel chatModel,
                            @Value("${rag.retrieval.top-k:5}") int topK) {
        this.embeddingService = embeddingService;
        this.chatModel = chatModel;
        this.topK = topK;
    }

    public String query(String question) {
        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("question 不能为空");
        }
        List<TextSegment> segments = embeddingService.search(question, topK);

        if (segments.isEmpty()) {
            return "未找到相关文档内容。请先上传文档再进行提问。";
        }

        String context = segments.stream()
                .map(TextSegment::text)
                .collect(Collectors.joining("\n---\n"));

        String prompt = String.format(PROMPT_TEMPLATE, context, question);
        try {
            Response<AiMessage> response = chatModel.generate(UserMessage.from(prompt));
            return response.content().text();
        } catch (Exception e) {
            log.error("LLM call failed for question: {}", question.substring(0, Math.min(50, question.length())), e);
            return "抱歉，AI 服务暂时不可用，请稍后重试。";
        }
    }
}
