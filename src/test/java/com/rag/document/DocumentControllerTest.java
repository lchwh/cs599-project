package com.rag.document;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DocumentController.class)
class DocumentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DocumentParser documentParser;

    @MockBean
    private TextSplitter textSplitter;

    @MockBean
    private EmbeddingService embeddingService;

    @Test
    void shouldUploadDocument() throws Exception {
        when(documentParser.parse(any(java.io.InputStream.class), any()))
                .thenReturn("测试内容");
        when(textSplitter.split("测试内容")).thenReturn(List.of("测试内容"));

        MockMultipartFile file = new MockMultipartFile(
                "file", "test.txt", "text/plain", "测试内容".getBytes());

        mockMvc.perform(multipart("/api/documents/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("test.txt"));
    }

    @Test
    void shouldListDocuments() throws Exception {
        mockMvc.perform(get("/api/documents"))
                .andExpect(status().isOk());
    }
}
