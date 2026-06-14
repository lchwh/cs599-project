package com.rag.retrieval;

import com.rag.document.EmbeddingService;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.output.Response;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RetrievalService {

    private static final int DEFAULT_TOP_K = 3;
    private static final String PROMPT_TEMPLATE = """
            你是一个学习助手，请根据以下参考资料回答用户的问题。
            如果参考资料中没有相关信息，请如实告知用户。

            参考资料：
            %s

            用户问题：%s

            回答：""";

    private final EmbeddingService embeddingService;
    private final OpenAiChatModel chatModel;

    public RetrievalService(EmbeddingService embeddingService, OpenAiChatModel chatModel) {
        this.embeddingService = embeddingService;
        this.chatModel = chatModel;
    }

    public String query(String question) {
        List<TextSegment> segments = embeddingService.search(question, DEFAULT_TOP_K);

        if (segments.isEmpty()) {
            return "未找到相关文档内容。请先上传文档再进行提问。";
        }

        String context = segments.stream()
                .map(TextSegment::text)
                .collect(Collectors.joining("\n---\n"));

        String prompt = String.format(PROMPT_TEMPLATE, context, question);
        Response<AiMessage> response = chatModel.generate(UserMessage.from(prompt));
        return response.content().text();
    }
}
