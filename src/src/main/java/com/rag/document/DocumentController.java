package com.rag.document;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ExecutorService;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private static final Logger log = LoggerFactory.getLogger(DocumentController.class);

    private final DocumentParser documentParser;
    private final TextSplitter textSplitter;
    private final EmbeddingService embeddingService;
    private final DocumentStore documentStore;
    private final ExecutorService taskExecutor;

    public DocumentController(DocumentParser documentParser,
                              TextSplitter textSplitter,
                              EmbeddingService embeddingService,
                              DocumentStore documentStore,
                              ExecutorService taskExecutor) {
        this.documentParser = documentParser;
        this.textSplitter = textSplitter;
        this.embeddingService = embeddingService;
        this.documentStore = documentStore;
        this.taskExecutor = taskExecutor;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) {
        try {
            String text = documentParser.parse(file.getInputStream(), file.getOriginalFilename());
            List<String> segments = textSplitter.split(text);

            String id = UUID.randomUUID().toString().substring(0, 8);
            String fileName = file.getOriginalFilename();
            long fileSize = file.getSize();
            int segmentCount = segments.size();
            DocumentRecord record = new DocumentRecord(id, fileName, segmentCount, fileSize);
            documentStore.save(record);

            // 批量嵌入放后台线程，接口秒返
            taskExecutor.execute(() -> {
                try {
                    int count = embeddingService.embedBatch(segments, fileName);
                    log.info("Batch embedding done: {} segments for {}", count, fileName);
                } catch (Exception e) {
                    log.error("Batch embedding failed for {}", fileName, e);
                }
            });

            Map<String, Object> response = new LinkedHashMap<>();
            response.put("id", id);
            response.put("fileName", fileName);
            response.put("segmentCount", segmentCount);
            response.put("fileSize", fileSize);
            return ResponseEntity.ok(response);

        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "文档处理失败: " + e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<DocumentRecord>> list() {
        return ResponseEntity.ok(documentStore.getAll());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> delete(@PathVariable String id) {
        DocumentRecord removed = documentStore.removeDocument(id);
        if (removed == null) {
            return ResponseEntity.notFound().build();
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("deleted", true);
        response.put("id", id);
        response.put("fileName", removed.fileName());
        return ResponseEntity.ok(response);
    }
}
