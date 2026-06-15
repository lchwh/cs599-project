package com.rag.agent;

import com.rag.config.RagProperties;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Configuration
public class AgentConfig {

    private final RagProperties ragProperties;

    public AgentConfig(RagProperties ragProperties) {
        this.ragProperties = ragProperties;
    }

    @Bean
    public Map<String, ChatMemory> sessionMemories() {
        return new ConcurrentHashMap<>();
    }

    @Bean
    public RagAgent ragAgent(OpenAiChatModel chatModel,
                              OpenAiStreamingChatModel streamingChatModel,
                              Map<String, ChatMemory> sessionMemories,
                              AgentTools agentTools) {
        return AiServices.builder(RagAgent.class)
                .chatLanguageModel(chatModel)
                .streamingChatLanguageModel(streamingChatModel)
                .chatMemoryProvider(sessionId -> {
                    String sid = sessionId != null ? sessionId.toString() : "default";
                    return sessionMemories.computeIfAbsent(sid,
                            k -> MessageWindowChatMemory.withMaxMessages(
                                    ragProperties.getMemory().getMaxMessages()));
                })
                .tools(agentTools)
                .build();
    }
}
