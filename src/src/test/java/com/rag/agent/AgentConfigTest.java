package com.rag.agent;

import com.rag.config.RagProperties;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AgentConfigTest {

    @Autowired
    private RagAgent ragAgent;

    @Autowired
    private Map<String, ChatMemory> sessionMemories;

    @Autowired
    private AgentTools agentTools;

    @Autowired
    private RagProperties ragProperties;

    @Autowired
    private OpenAiChatModel chatModel;

    @Autowired
    private OpenAiEmbeddingModel embeddingModel;

    @Test
    void shouldCreateRagAgentBean() {
        assertNotNull(ragAgent, "RagAgent bean should exist");
    }

    @Test
    void shouldCreateAgentToolsBean() {
        assertNotNull(agentTools, "AgentTools bean should exist");
    }

    @Test
    void shouldCreateSessionMemoriesBean() {
        assertNotNull(sessionMemories, "Session memories map should exist");
    }

    @Test
    void shouldConfigureMaxMessagesFromProperties() {
        int maxMessages = ragProperties.getMemory().getMaxMessages();
        assertTrue(maxMessages > 0, "maxMessages should be positive");
        assertEquals(10, maxMessages, "default maxMessages should be 10");
    }

    @Test
    void shouldCreateChatModelBean() {
        assertNotNull(chatModel, "OpenAiChatModel bean should exist");
    }

    @Test
    void shouldCreateEmbeddingModelBean() {
        assertNotNull(embeddingModel, "OpenAiEmbeddingModel bean should exist");
    }
}
