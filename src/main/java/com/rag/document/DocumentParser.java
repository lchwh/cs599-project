package com.rag.document;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.apache.tika.exception.ZeroByteFileException;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

@Component
public class DocumentParser {

    private final Tika tika;

    public DocumentParser() {
        this.tika = new Tika();
    }

    public String parse(Path filePath) throws IOException {
        try (InputStream in = Files.newInputStream(filePath)) {
            return tika.parseToString(in).trim();
        } catch (ZeroByteFileException e) {
            return "";
        } catch (TikaException e) {
            throw new IOException("文档解析失败: " + filePath.getFileName(), e);
        }
    }

    public String parse(InputStream inputStream, String fileName) throws IOException {
        try {
            return tika.parseToString(inputStream).trim();
        } catch (ZeroByteFileException e) {
            return "";
        } catch (TikaException e) {
            throw new IOException("文档解析失败: " + fileName, e);
        }
    }
}
