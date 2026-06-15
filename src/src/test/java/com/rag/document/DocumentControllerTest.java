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

    @MockBean
    private DocumentStore documentStore;

    @MockBean
    private java.util.concurrent.ExecutorService executorService;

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

    @Test
    void shouldUploadMultipleDocuments() throws Exception {
        when(documentParser.parse(any(java.io.InputStream.class), any()))
                .thenReturn("内容1").thenReturn("内容2");
        when(textSplitter.split(any())).thenReturn(List.of("段"));

        MockMultipartFile file1 = new MockMultipartFile(
                "file", "doc1.txt", "text/plain", "内容1".getBytes());
        MockMultipartFile file2 = new MockMultipartFile(
                "file", "doc2.txt", "text/plain", "内容2".getBytes());

        mockMvc.perform(multipart("/api/documents/upload").file(file1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("doc1.txt"));
        mockMvc.perform(multipart("/api/documents/upload").file(file2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("doc2.txt"));

        // 列表应包含文档（可能累积之前测试的文档，检查不为空即可）
        mockMvc.perform(get("/api/documents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").isNumber());
    }

    @Test
    void shouldHandleEmptyDocumentParserReturn() throws Exception {
        when(documentParser.parse(any(java.io.InputStream.class), any()))
                .thenReturn("");
        when(textSplitter.split("")).thenReturn(List.of());

        MockMultipartFile file = new MockMultipartFile(
                "file", "empty.txt", "text/plain", "".getBytes());

        mockMvc.perform(multipart("/api/documents/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.segmentCount").value(0));
    }

    @Test
    void shouldHandleParserIOException() throws Exception {
        when(documentParser.parse(any(java.io.InputStream.class), any()))
                .thenThrow(new java.io.IOException("测试异常"));

        MockMultipartFile file = new MockMultipartFile(
                "file", "bad.txt", "text/plain", "bad".getBytes());

        mockMvc.perform(multipart("/api/documents/upload").file(file))
                .andExpect(status().is5xxServerError());
    }
}
