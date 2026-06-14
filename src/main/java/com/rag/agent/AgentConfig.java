package com.rag.agent;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.service.AiServices;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfig {

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.withMaxMessages(10);
    }

    @Bean
    public RagAgent ragAgent(OpenAiChatModel chatModel, ChatMemory chatMemory,
                              AgentTools agentTools) {
        return AiServices.builder(RagAgent.class)
                .chatLanguageModel(chatModel)
                .chatMemory(chatMemory)
                .tools(agentTools)
                .build();
    }
}
