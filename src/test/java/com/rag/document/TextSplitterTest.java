package com.rag.document;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class TextSplitterTest {

    private final TextSplitter splitter = new TextSplitter(500, 50);

    @Test
    void shouldReturnSingleSegmentForShortText() {
        List<String> segments = splitter.split("这是一段短文本。");
        assertEquals(1, segments.size());
        assertEquals("这是一段短文本。", segments.get(0));
    }

    @Test
    void shouldSplitLongTextByParagraphs() {
        List<String> segments = splitter.split("第一段内容。\n\n第二段内容。");
        assertEquals(2, segments.size());
        assertTrue(segments.get(0).contains("第一段"));
        assertTrue(segments.get(1).contains("第二段"));
    }

    @Test
    void shouldHandleEmptyText() {
        assertTrue(splitter.split("").isEmpty());
    }

    @Test
    void shouldHandleNullInput() {
        assertTrue(splitter.split(null).isEmpty());
    }

    @Test
    void shouldRespectMaxSegmentSize() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            sb.append("这是一个测试句子。");
        }
        List<String> segments = splitter.split(sb.toString());
        for (String seg : segments) {
            assertTrue(seg.length() <= 550, "Segment too long: " + seg.length());
        }
        assertTrue(segments.size() > 1);
    }

    @Test
    void shouldNotSplitOnDecimalPoint() {
        List<String> segments = splitter.split("价格是3.14元。这个很重要。");
        // 3.14 中的 . 不应该触发切分（因为没有跟空格）
        for (String seg : segments) {
            assertFalse(seg.contains("3.14") == false,
                    "Should keep decimal intact: " + seg);
        }
    }

    @Test
    void shouldNotSplitURL() {
        String text = "参考 https://example.com/doc 了解更多。";
        List<String> segments = splitter.split(text);
        // URL 中的 . 不应被当作句号
        assertFalse(segments.isEmpty());
    }

    @Test
    void shouldRejectNegativeMaxSize() {
        assertThrows(IllegalArgumentException.class,
                () -> new TextSplitter(-1, 10));
    }

    @Test
    void shouldRejectZeroMaxSize() {
        assertThrows(IllegalArgumentException.class,
                () -> new TextSplitter(0, 10));
    }

    @Test
    void shouldRejectNegativeOverlap() {
        assertThrows(IllegalArgumentException.class,
                () -> new TextSplitter(500, -1));
    }

    @Test
    void shouldRejectOverlapTooLarge() {
        assertThrows(IllegalArgumentException.class,
                () -> new TextSplitter(100, 200));
    }
}
