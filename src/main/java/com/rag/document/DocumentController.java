package com.rag.document;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentParser documentParser;
    private final TextSplitter textSplitter;
    private final EmbeddingService embeddingService;
    private final Map<String, DocumentRecord> documents = new ConcurrentHashMap<>();

    public DocumentController(DocumentParser documentParser,
                              TextSplitter textSplitter,
                              EmbeddingService embeddingService) {
        this.documentParser = documentParser;
        this.textSplitter = textSplitter;
        this.embeddingService = embeddingService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) {
        try {
            String text = documentParser.parse(file.getInputStream(), file.getOriginalFilename());
            List<String> segments = textSplitter.split(text);

            for (String segment : segments) {
                embeddingService.embed(segment);
            }

            String id = UUID.randomUUID().toString().substring(0, 8);
            DocumentRecord record = new DocumentRecord(id, file.getOriginalFilename(),
                    segments.size(), file.getSize());
            documents.put(id, record);

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("id", id);
            response.put("fileName", file.getOriginalFilename());
            response.put("segmentCount", segments.size());
            response.put("fileSize", file.getSize());
            return ResponseEntity.ok(response);

        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "文档处理失败: " + e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<DocumentRecord>> list() {
        return ResponseEntity.ok(new ArrayList<>(documents.values()));
    }
}
