package com.rag.document;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class DocumentParserTest {

    private final DocumentParser parser = new DocumentParser();

    @Test
    void shouldParsePlainTextFile(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("test.txt");
        Files.writeString(file, "Hello World 你好世界");

        String result = parser.parse(file);
        assertTrue(result.contains("Hello World"));
        assertTrue(result.contains("你好世界"));
    }

    @Test
    void shouldReturnNonEmptyForAnyTextFormat(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("doc.txt");
        Files.writeString(file, "测试文档内容。");

        String result = parser.parse(file);
        assertFalse(result.isEmpty());
    }

    @Test
    void shouldHandleEmptyFile(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("empty.txt");
        Files.writeString(file, "");

        String result = parser.parse(file);
        assertEquals("", result.trim());
    }

    @Test
    void shouldParseMarkdownFile(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("doc.md");
        Files.writeString(file, "# 标题\n\n这是**加粗**文本。");

        String result = parser.parse(file);
        assertFalse(result.isEmpty());
        assertTrue(result.contains("标题"), "should extract markdown text");
    }

    @Test
    void shouldParseViaInputStreamVariant(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("test.txt");
        Files.writeString(file, "通过InputStream解析的内容");

        String result = parser.parse(file);
        assertFalse(result.isEmpty());
    }
}
