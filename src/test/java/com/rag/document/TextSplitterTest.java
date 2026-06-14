package com.rag.document;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class TextSplitterTest {

    private final TextSplitter splitter = new TextSplitter(500, 50);

    @Test
    void shouldReturnSingleSegmentForShortText() {
        String text = "这是一段短文本。";
        List<String> segments = splitter.split(text);
        assertEquals(1, segments.size());
        assertEquals("这是一段短文本。", segments.get(0));
    }

    @Test
    void shouldSplitLongTextByParagraphs() {
        String text = "第一段内容。\n\n第二段内容。";
        List<String> segments = splitter.split(text);
        assertEquals(2, segments.size());
        assertTrue(segments.get(0).contains("第一段"));
        assertTrue(segments.get(1).contains("第二段"));
    }

    @Test
    void shouldHandleEmptyText() {
        List<String> segments = splitter.split("");
        assertTrue(segments.isEmpty());
    }

    @Test
    void shouldRespectMaxSegmentSize() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            sb.append("这是一个测试句子。");
        }
        List<String> segments = splitter.split(sb.toString());
        for (String seg : segments) {
            assertTrue(seg.length() <= 500 + 50, "Segment too long: " + seg.length());
        }
        assertTrue(segments.size() > 1);
    }
}
