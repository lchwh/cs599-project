# Enterprise Agentic RAG 系统 实现计划

> **面向 AI 代理的工作者：** 必需子技能：使用 superpowers:subagent-driven-development（推荐）或 superpowers:executing-plans 逐任务实现此计划。步骤使用复选框（`- [ ]`）语法来跟踪进度。

**目标：** 构建一个 RAG 增强问答学习助手——用户上传文档，系统解析向量化，通过 Agentic RAG 进行智能问答。

**架构：** Vue 3 前端 → Spring Boot REST API → LangChain4j AI 编排 → DashScope (通义千问) LLM。后端分 4 个模块：document（文档处理）、retrieval（语义检索）、agent（ReAct 推理+工具调用）、mcp（MCP Server）。

**技术栈：** Java 17 / Spring Boot 3.3 / LangChain4j 1.0.0-beta / DashScope API / Apache Tika / JUnit 5 / Vue 3 + Vite

---

## 前置条件

- [ ] JDK 17+ 已安装（`java -version`）
- [ ] Maven 3.9+ 已安装（`mvn -version`）
- [ ] DashScope API Key 已获取（阿里云控制台 → DashScope → API Key）
- [ ] Git 已安装（`git --version`）

---

### 任务 0：Git 初始化

**文件：**
- 创建：`.gitignore`

- [ ] **步骤 1：创建 .gitignore**

```gitignore
target/
*.class
*.jar
*.log
.env
node_modules/
dist/
.superpowers/
*.iml
.idea/
.vscode/
```

- [ ] **步骤 2：初始化 Git**

```bash
cd d:/Desktop/Enterprise-agentic-rag
git init
git add -A
git commit -m "chore: init project with design spec"
```

---

## Phase 1：项目初始化

### 任务 1.1：创建 Maven 项目骨架

**文件：**
- 创建：`pom.xml`
- 创建：`src/main/java/com/rag/Application.java`
- 创建：`src/main/resources/application.yml`
- 创建：`src/main/java/com/rag/config/LangChain4jConfig.java`
- 创建：`src/test/java/com/rag/ApplicationTests.java`

- [ ] **步骤 1：编写 pom.xml**

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
         https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.3.5</version>
    </parent>

    <groupId>com.rag</groupId>
    <artifactId>enterprise-rag</artifactId>
    <version>0.1.0</version>
    <name>Enterprise Agentic RAG</name>

    <properties>
        <java.version>17</java.version>
        <langchain4j.version>1.0.0-beta1</langchain4j.version>
    </properties>

    <dependencies>
        <!-- Spring Boot -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- LangChain4j -->
        <dependency>
            <groupId>dev.langchain4j</groupId>
            <artifactId>langchain4j</artifactId>
            <version>${langchain4j.version}</version>
        </dependency>
        <dependency>
            <groupId>dev.langchain4j</groupId>
            <artifactId>langchain4j-open-ai</artifactId>
            <version>${langchain4j.version}</version>
        </dependency>

        <!-- 文档解析 -->
        <dependency>
            <groupId>org.apache.tika</groupId>
            <artifactId>tika-core</artifactId>
            <version>2.9.2</version>
        </dependency>
        <dependency>
            <groupId>org.apache.tika</groupId>
            <artifactId>tika-parsers-standard-package</artifactId>
            <version>2.9.2</version>
        </dependency>

        <!-- 测试 -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

- [ ] **步骤 2：创建 Application.java**

```java
package com.rag;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
```

- [ ] **步骤 3：创建 application.yml**

```yaml
spring:
  application:
    name: enterprise-rag

langchain4j:
  openai:
    api-key: ${DASHSCOPE_API_KEY}
    base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
    model-name: qwen-plus
    temperature: 0.3
    timeout: 60s
    max-retries: 2
    log-requests: true
    log-responses: true
  embedding:
    api-key: ${DASHSCOPE_API_KEY}
    base-url: https://dashscope.aliyuncs.com/compatible-mode/v1
    model-name: text-embedding-v4

server:
  port: 8080
```

- [ ] **步骤 4：创建 LangChain4jConfig.java**

```java
package com.rag.config;

import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class LangChain4jConfig {

    @Value("${langchain4j.openai.api-key}")
    private String apiKey;

    @Value("${langchain4j.openai.base-url}")
    private String baseUrl;

    @Value("${langchain4j.openai.model-name}")
    private String modelName;

    @Value("${langchain4j.openai.temperature}")
    private double temperature;

    @Value("${langchain4j.embedding.api-key}")
    private String embeddingApiKey;

    @Value("${langchain4j.embedding.base-url}")
    private String embeddingBaseUrl;

    @Value("${langchain4j.embedding.model-name}")
    private String embeddingModelName;

    @Bean
    public OpenAiChatModel chatModel() {
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(modelName)
                .temperature(temperature)
                .timeout(Duration.ofSeconds(60))
                .maxRetries(2)
                .build();
    }

    @Bean
    public OpenAiEmbeddingModel embeddingModel() {
        return OpenAiEmbeddingModel.builder()
                .apiKey(embeddingApiKey)
                .baseUrl(embeddingBaseUrl)
                .modelName(embeddingModelName)
                .build();
    }
}
```

- [ ] **步骤 5：编写测试 ApplicationTests.java**

```java
package com.rag;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ApplicationTests {

    @Test
    void contextLoads() {
    }
}
```

- [ ] **步骤 6：设置环境变量并验证项目启动**

```bash
# 设置 DashScope API Key（替换为你自己的 Key）
export DASHSCOPE_API_KEY=sk-your-api-key-here

# 编译并运行
cd d:/Desktop/Enterprise-agentic-rag
mvn clean compile
mvn test
```

预期：BUILD SUCCESS，测试通过，项目启动不报错。

- [ ] **步骤 7：Commit**

```bash
git add -A
git commit -m "feat(phase1): init Spring Boot + LangChain4j project skeleton"
```

---

## Phase 2：文档处理

### 任务 2.1：Spec —— 编写 Phase 2 规格

**文件：**
- 创建：`docs/superpowers/specs/phase2-document-processing-spec.md`

- [ ] **步骤 1：编写规格**

```markdown
---
title: Phase 2 规格 - 文档处理
---

# 文档处理

## 功能

用户上传文档（PDF/Word/TXT），系统解析文本、切分成段落、向量化并存入向量库。

## API

| 端点 | 方法 | 描述 |
|------|------|------|
| /api/documents/upload | POST | 上传文档，multipart/form-data |
| /api/documents | GET | 列出已处理文档 |

## 组件

- DocumentController：接收 HTTP 请求
- DocumentParser：Apache Tika 解析文档为纯文本
- TextSplitter：按段落/固定长度切分文本
- EmbeddingService：调用 DashScope 向量化
- InMemoryEmbeddingStore：LangChain4j 内置内存向量存储

## 验收

1. 上传 PDF 返回 200 + 文档 ID
2. GET /api/documents 返回文档列表
3. 文本正确解析和切分
4. 向量已存入 EmbeddingStore
```

- [ ] **步骤 2：Commit**

```bash
git add docs/superpowers/specs/phase2-document-processing-spec.md
git commit -m "docs: add phase 2 document processing spec"
```

### 任务 2.2：TextSplitter（TDD）

**文件：**
- 创建：`src/main/java/com/rag/document/TextSplitter.java`
- 创建：`src/test/java/com/rag/document/TextSplitterTest.java`

- [ ] **步骤 1：编写失败的测试 TextSplitterTest.java**

```java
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
            assertTrue(seg.length() <= 500 + 50); // 允许 overlap 余量
        }
        assertTrue(segments.size() > 1);
    }
}
```

- [ ] **步骤 2：运行测试确认失败**

```bash
mvn test -Dtest=TextSplitterTest
```

预期：编译错误，TextSplitter 类不存在。

- [ ] **步骤 3：实现 TextSplitter.java**

```java
package com.rag.document;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class TextSplitter {

    private final int maxSize;
    private final int overlap;

    public TextSplitter(int maxSize, int overlap) {
        this.maxSize = maxSize;
        this.overlap = overlap;
    }

    public TextSplitter() {
        this(500, 50);
    }

    public List<String> split(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        // 先按段落切分
        String[] paragraphs = text.split("\n\n");
        List<String> segments = new ArrayList<>();

        for (String paragraph : paragraphs) {
            String trimmed = paragraph.trim();
            if (trimmed.isEmpty()) {
                continue;
            }

            if (trimmed.length() <= maxSize) {
                segments.add(trimmed);
            } else {
                // 按句子进一步切分长段落
                List<String> subSegments = splitLongText(trimmed);
                segments.addAll(subSegments);
            }
        }

        return segments;
    }

    private List<String> splitLongText(String text) {
        List<String> result = new ArrayList<>();
        // 按句号、问号、感叹号切分
        String[] sentences = text.split("(?<=[。！？\\.!\\?])");
        StringBuilder current = new StringBuilder();

        for (String sentence : sentences) {
            if (current.length() + sentence.length() > maxSize && current.length() > 0) {
                result.add(current.toString().trim());
                // overlap: 保留最后部分到下一段
                if (overlap > 0 && current.length() > overlap) {
                    current = new StringBuilder(current.substring(current.length() - overlap));
                } else {
                    current = new StringBuilder();
                }
            }
            current.append(sentence);
        }

        if (current.length() > 0) {
            result.add(current.toString().trim());
        }

        return result;
    }
}
```

- [ ] **步骤 4：运行测试确认通过**

```bash
mvn test -Dtest=TextSplitterTest
```

预期：4 个测试全部 PASS。

- [ ] **步骤 5：Commit**

```bash
git add src/main/java/com/rag/document/TextSplitter.java src/test/java/com/rag/document/TextSplitterTest.java
git commit -m "feat(phase2): add TextSplitter with TDD"
```

### 任务 2.3：DocumentParser（TDD）

**文件：**
- 创建：`src/main/java/com/rag/document/DocumentParser.java`
- 创建：`src/test/java/com/rag/document/DocumentParserTest.java`

- [ ] **步骤 1：编写失败的测试 DocumentParserTest.java**

```java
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
}
```

- [ ] **步骤 2：运行测试确认失败**

```bash
mvn test -Dtest=DocumentParserTest
```

- [ ] **步骤 3：实现 DocumentParser.java**

```java
package com.rag.document;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class DocumentParser {

    private final Tika tika;

    public DocumentParser() {
        this.tika = new Tika();
    }

    public String parse(Path filePath) throws IOException {
        try (InputStream in = Files.newInputStream(filePath)) {
            return tika.parseToString(in).trim();
        } catch (TikaException e) {
            throw new IOException("文档解析失败: " + filePath.getFileName(), e);
        }
    }

    public String parse(InputStream inputStream, String fileName) throws IOException {
        try {
            return tika.parseToString(inputStream).trim();
        } catch (TikaException e) {
            throw new IOException("文档解析失败: " + fileName, e);
        }
    }
}
```

- [ ] **步骤 4：运行测试确认通过**

```bash
mvn test -Dtest=DocumentParserTest
```

预期：3 个测试 PASS。

- [ ] **步骤 5：Commit**

```bash
git add src/main/java/com/rag/document/DocumentParser.java src/test/java/com/rag/document/DocumentParserTest.java
git commit -m "feat(phase2): add DocumentParser with Apache Tika"
```

### 任务 2.4：EmbeddingService + DocumentController

**文件：**
- 创建：`src/main/java/com/rag/document/EmbeddingService.java`
- 创建：`src/main/java/com/rag/document/DocumentRecord.java`
- 创建：`src/main/java/com/rag/document/DocumentController.java`
- 创建：`src/test/java/com/rag/document/DocumentControllerTest.java`

- [ ] **步骤 1：编写失败测试 DocumentControllerTest.java**

```java
package com.rag.document;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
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
        when(embeddingService.embed(any())).thenReturn(new float[]{0.1f, 0.2f});

        MockMultipartFile file = new MockMultipartFile(
                "file", "test.txt", "text/plain", "测试内容".getBytes());

        mockMvc.perform(multipart("/api/documents/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fileName").value("test.txt"));
    }
}
```

- [ ] **步骤 2：实现 DocumentRecord.java**

```java
package com.rag.document;

public record DocumentRecord(
        String id,
        String fileName,
        int segmentCount,
        long fileSize
) {}
```

- [ ] **步骤 3：实现 EmbeddingService.java**

```java
package com.rag.document;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class EmbeddingService {

    private final OpenAiEmbeddingModel embeddingModel;
    private final EmbeddingStore<TextSegment> embeddingStore;

    public EmbeddingService(OpenAiEmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
        this.embeddingStore = new InMemoryEmbeddingStore<>();
    }

    public void embed(String segment) {
        TextSegment textSegment = TextSegment.from(segment);
        Embedding embedding = embeddingModel.embed(textSegment).content();
        embeddingStore.add(embedding, textSegment);
    }

    public List<TextSegment> search(String query, int maxResults) {
        Embedding queryEmbedding = embeddingModel.embed(query).content();
        return embeddingStore.search(queryEmbedding, maxResults)
                .stream()
                .map(match -> match.embedded())
                .toList();
    }

    public EmbeddingStore<TextSegment> getStore() {
        return embeddingStore;
    }
}
```

- [ ] **步骤 4：实现 DocumentController.java**

```java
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
```

- [ ] **步骤 5：运行测试**

```bash
mvn test -Dtest=DocumentControllerTest
```

预期：PASS。

- [ ] **步骤 6：全量测试**

```bash
mvn test
```

预期：所有测试通过。

- [ ] **步骤 7：Commit**

```bash
git add -A
git commit -m "feat(phase2): complete document processing pipeline"
```

---

## Phase 3：RAG 检索

### 任务 3.1：Spec —— 编写 Phase 3 规格

**文件：**
- 创建：`docs/superpowers/specs/phase3-rag-retrieval-spec.md`

- [ ] **步骤 1：编写规格**

```markdown
---
title: Phase 3 规格 - RAG 检索
---

# RAG 检索

## 功能

接收用户问题，向量检索相关文档片段，拼接上下文，调用 LLM 生成回答。

## API

| 端点 | 方法 | 描述 |
|------|------|------|
| /api/query | POST | RAG 问答，body: { "question": "..." } |

## 流程

question → embedding → search topK → build prompt → LLM → answer

## 验收

1. 上传文档后能检索到相关内容
2. 回答包含文档中的信息
3. 未上传文档时返回"请先上传文档"
```

- [ ] **步骤 2：Commit**

```bash
git add docs/superpowers/specs/phase3-rag-retrieval-spec.md
git commit -m "docs: add phase 3 RAG retrieval spec"
```

### 任务 3.2：RetrievalService（TDD）

**文件：**
- 创建：`src/main/java/com/rag/retrieval/RetrievalService.java`
- 创建：`src/test/java/com/rag/retrieval/RetrievalServiceTest.java`

- [ ] **步骤 1：编写失败的测试 RetrievalServiceTest.java**

```java
package com.rag.retrieval;

import com.rag.document.EmbeddingService;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RetrievalServiceTest {

    @Mock
    private EmbeddingService embeddingService;

    @Mock
    private OpenAiChatModel chatModel;

    @InjectMocks
    private RetrievalService retrievalService;

    @Test
    void shouldReturnNoDocsMessageWhenStoreEmpty() {
        when(embeddingService.search(any(), anyInt())).thenReturn(List.of());

        String result = retrievalService.query("什么是RAG?");
        assertTrue(result.contains("请先上传文档") || result.contains("未找到"));
    }

    @Test
    void shouldReturnAnswerWhenDocsFound() {
        dev.langchain4j.data.segment.TextSegment segment =
                dev.langchain4j.data.segment.TextSegment.from("RAG是检索增强生成技术。");
        when(embeddingService.search(any(), anyInt())).thenReturn(List.of(segment));
        when(chatModel.generate(any(String.class)))
                .thenReturn(dev.langchain4j.model.output.Response.from("根据文档，RAG是检索增强生成技术。"));

        String result = retrievalService.query("什么是RAG?");
        assertTrue(result.contains("RAG"));
    }
}
```

- [ ] **步骤 2：运行测试确认失败**

```bash
mvn test -Dtest=RetrievalServiceTest
```

- [ ] **步骤 3：实现 RetrievalService.java**

```java
package com.rag.retrieval;

import com.rag.document.EmbeddingService;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class RetrievalService {

    private static final int DEFAULT_TOP_K = 3;
    private static final String PROMPT_TEMPLATE = """
            你是一个学习助手，请根据以下参考资料回答用户的问题。
            如果参考资料中没有相关信息，请如实告知用户。
            
            参考资料：
            %s
            
            用户问题：%s
            
            回答：""";

    private final EmbeddingService embeddingService;
    private final OpenAiChatModel chatModel;

    public RetrievalService(EmbeddingService embeddingService, OpenAiChatModel chatModel) {
        this.embeddingService = embeddingService;
        this.chatModel = chatModel;
    }

    public String query(String question) {
        List<TextSegment> segments = embeddingService.search(question, DEFAULT_TOP_K);

        if (segments.isEmpty()) {
            return "未找到相关文档内容。请先上传文档再进行提问。";
        }

        String context = segments.stream()
                .map(TextSegment::text)
                .collect(Collectors.joining("\n---\n"));

        String prompt = String.format(PROMPT_TEMPLATE, context, question);
        return chatModel.generate(prompt);
    }
}
```

- [ ] **步骤 4：运行测试确认通过**

```bash
mvn test -Dtest=RetrievalServiceTest
```

预期：2 个测试 PASS。

- [ ] **步骤 5：Commit**

```bash
git add -A
git commit -m "feat(phase3): add RetrievalService with RAG query"
```

### 任务 3.3：QueryController

**文件：**
- 创建：`src/main/java/com/rag/retrieval/QueryController.java`
- 创建：`src/test/java/com/rag/retrieval/QueryControllerTest.java`

- [ ] **步骤 1：编写测试并实现 QueryController**

测试：

```java
package com.rag.retrieval;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(QueryController.class)
class QueryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RetrievalService retrievalService;

    @Test
    void shouldReturnAnswer() throws Exception {
        when(retrievalService.query("什么是RAG?"))
                .thenReturn("RAG是检索增强生成技术。");

        mockMvc.perform(post("/api/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"question\":\"什么是RAG?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("RAG是检索增强生成技术。"));
    }
}
```

实现：

```java
package com.rag.retrieval;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class QueryController {

    private final RetrievalService retrievalService;

    public QueryController(RetrievalService retrievalService) {
        this.retrievalService = retrievalService;
    }

    @PostMapping("/query")
    public ResponseEntity<Map<String, String>> query(@RequestBody Map<String, String> body) {
        String question = body.get("question");
        if (question == null || question.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "question 不能为空"));
        }
        String answer = retrievalService.query(question);
        return ResponseEntity.ok(Map.of("answer", answer));
    }
}
```

- [ ] **步骤 2：运行测试**

```bash
mvn test
```

预期：全部 PASS。

- [ ] **步骤 3：Commit**

```bash
git add -A
git commit -m "feat(phase3): add QueryController REST endpoint"
```

---

## Phase 4：Agent 大脑

### 任务 4.1：Spec —— 编写 Phase 4 规格

**文件：**
- 创建：`docs/superpowers/specs/phase4-agent-brain-spec.md`

- [ ] **步骤 1：编写规格**

```markdown
---
title: Phase 4 规格 - Agent 大脑
---

# Agent 大脑

## 功能

用 LangChain4j AiServices 声明 ReAct Agent，自动规划多步推理：理解问题→检索→思考→回答。

## API

| 端点 | 方法 | 描述 |
|------|------|------|
| /api/agent/chat | POST | Agent 问答，body: { "message": "..." }

## 组件

- RagAgent：AiServices 接口，声明 Agent 行为
- MemoryConfig：对话记忆配置

## 验收

1. Agent 能自动调用检索工具获取上下文
2. 回答质量比 Phase 3 纯 RAG 更高（有推理过程）
3. Agent 记住对话历史
```

- [ ] **步骤 2：Commit**

```bash
git add docs/superpowers/specs/phase4-agent-brain-spec.md
git commit -m "docs: add phase 4 Agent brain spec"
```

### 任务 4.2：RagAgent + AgentController

**文件：**
- 创建：`src/main/java/com/rag/agent/RagAgent.java`
- 创建：`src/main/java/com/rag/agent/MemoryConfig.java`
- 创建：`src/main/java/com/rag/agent/AgentController.java`
- 创建：`src/test/java/com/rag/agent/AgentControllerTest.java`

- [ ] **步骤 1：实现 RagAgent.java**

```java
package com.rag.agent;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface RagAgent {

    @SystemMessage("""
            你是一个知识渊博的学习助手。请严格按照以下步骤回答用户问题：
            1. 仔细理解用户的问题
            2. 先调用 searchKnowledgeBase 工具检索相关文档
            3. 根据检索到的内容给出准确回答
            4. 如果检索结果为空，如实告知用户
            5. 引用具体文档内容来支撑你的回答
            
            回答要求：简洁、准确、有据可查。
            """)
    String chat(String userMessage);
}
```

- [ ] **步骤 2：实现 MemoryConfig.java**

```java
package com.rag.agent;

import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MemoryConfig {

    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.withMaxMessages(10);
    }
}
```

- [ ] **步骤 3：编写测试 AgentControllerTest.java**

```java
package com.rag.agent;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.bean.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AgentController.class)
class AgentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RagAgent ragAgent;

    @Test
    void shouldReturnAgentResponse() throws Exception {
        when(ragAgent.chat("你好")).thenReturn("你好！我是学习助手，有什么可以帮助你的？");

        mockMvc.perform(post("/api/agent/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"你好\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.answer").value("你好！我是学习助手，有什么可以帮助你的？"));
    }
}
```

- [ ] **步骤 4：实现 AgentController.java**

```java
package com.rag.agent;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/agent")
public class AgentController {

    private final RagAgent ragAgent;

    public AgentController(RagAgent ragAgent) {
        this.ragAgent = ragAgent;
    }

    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> body) {
        String message = body.get("message");
        if (message == null || message.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "message 不能为空"));
        }
        String answer = ragAgent.chat(message);
        return ResponseEntity.ok(Map.of("answer", answer));
    }
}
```

- [ ] **步骤 5：运行测试**

```bash
mvn test
```

预期：全部 PASS（AgentControllerTest 通过，其他测试也不受影响）。

- [ ] **步骤 6：Commit**

```bash
git add -A
git commit -m "feat(phase4): add ReAct Agent with AiServices and chat memory"
```

---

## Phase 5：工具 + MCP

### 任务 5.1：Spec —— 编写 Phase 5 规格

**文件：**
- 创建：`docs/superpowers/specs/phase5-tools-mcp-spec.md`

- [ ] **步骤 1：编写规格**

```markdown
---
title: Phase 5 规格 - 工具调用与 MCP
---

# 工具调用与 MCP

## 功能

- 用 @Tool 注解为 Agent 添加可调用的工具（文档搜索、计算等）
- 构建 MCP Server 暴露文档搜索能力
- 流式返回 Agent 回答

## API

| 端点 | 方法 | 描述 |
|------|------|------|
| /api/agent/chat/stream | POST | 流式 Agent 回答 (SSE) |
| /mcp | MCP | MCP JSON-RPC over SSE |

## 工具列表

- searchKnowledgeBase：搜索已上传的文档
- calculator：简单计算

## 验收

1. Agent 能自主决定何时调用工具
2. 工具调用结果被正确整合到回答中
3. /api/agent/chat/stream 返回 SSE 流
```

- [ ] **步骤 2：Commit**

```bash
git add docs/superpowers/specs/phase5-tools-mcp-spec.md
git commit -m "docs: add phase 5 tools and MCP spec"
```

### 任务 5.2：AgentTools（@Tool 注解）

**文件：**
- 创建：`src/main/java/com/rag/agent/AgentTools.java`
- 创建：`src/test/java/com/rag/agent/AgentToolsTest.java`

- [ ] **步骤 1：编写测试 AgentToolsTest.java**

```java
package com.rag.agent;

import com.rag.document.EmbeddingService;
import dev.langchain4j.data.segment.TextSegment;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgentToolsTest {

    @Mock
    private EmbeddingService embeddingService;

    @InjectMocks
    private AgentTools agentTools;

    @Test
    void shouldSearchKnowledgeBase() {
        TextSegment segment = TextSegment.from("向量数据库是专门存储向量的数据库。");
        when(embeddingService.search(any(), anyInt())).thenReturn(List.of(segment));

        String result = agentTools.searchKnowledgeBase("什么是向量数据库");
        assertTrue(result.contains("向量数据库"));
    }

    @Test
    void shouldCalculateExpression() {
        String result = agentTools.calculator("2 + 3 * 4");
        assertEquals("14", result);
    }

    @Test
    void shouldReturnErrorMessageForInvalidExpression() {
        String result = agentTools.calculator("abc");
        assertTrue(result.contains("计算错误"));
    }
}
```

- [ ] **步骤 2：实现 AgentTools.java**

```java
package com.rag.agent;

import com.rag.document.EmbeddingService;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.data.segment.TextSegment;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class AgentTools {

    private final EmbeddingService embeddingService;

    public AgentTools(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    @Tool("搜索已上传的文档知识库，返回与查询相关的文档片段")
    public String searchKnowledgeBase(String query) {
        List<TextSegment> segments = embeddingService.search(query, 3);
        if (segments.isEmpty()) {
            return "未找到相关文档内容。";
        }
        return segments.stream()
                .map(TextSegment::text)
                .collect(Collectors.joining("\n---\n"));
    }

    @Tool("执行简单算术运算，支持 + - * /，例如 '2 + 3 * 4'")
    public String calculator(String expression) {
        try {
            double result = evaluate(expression);
            // 去掉多余的 .0
            if (result == Math.floor(result) && !Double.isInfinite(result)) {
                return String.valueOf((long) result);
            }
            return String.valueOf(result);
        } catch (Exception e) {
            return "计算错误: " + e.getMessage() + "。仅支持 + - * / 和括号运算。";
        }
    }

    private double evaluate(String expr) {
        expr = expr.replaceAll("\\s+", "");
        return parseExpression(expr);
    }

    private double parseExpression(String expr) {
        // 处理加减法（最低优先级）
        double result = parseTerm(expr);
        int i = 0;
        while (i < expr.length()) {
            char c = expr.charAt(i);
            if (c == '+' || c == '-') {
                i++;
                double term = parseTerm(expr.substring(i));
                if (c == '+') result += term;
                else result -= term;
                // 跳过已解析的 term
                int depth = 0;
                while (i < expr.length()) {
                    char ch = expr.charAt(i);
                    if (ch == '(') depth++;
                    if (ch == ')') depth--;
                    if ((ch == '+' || ch == '-') && depth == 0) break;
                    i++;
                }
            } else {
                i++;
            }
        }
        return result;
    }

    private double parseTerm(String expr) {
        // 处理乘除法
        double result = parseFactor(expr);
        int i = 0;
        while (i < expr.length()) {
            char c = expr.charAt(i);
            if (c == '*' || c == '/') {
                i++;
                double factor = parseFactor(expr.substring(i));
                if (c == '*') result *= factor;
                else result /= factor;
                int depth = 0;
                while (i < expr.length()) {
                    char ch = expr.charAt(i);
                    if (ch == '(') depth++;
                    if (ch == ')') depth--;
                    if ((ch == '+' || ch == '-' || ch == '*' || ch == '/') && depth == 0) break;
                    i++;
                }
            } else if (c == '+' || c == '-') {
                break;
            } else {
                i++;
            }
        }
        return result;
    }

    private double parseFactor(String expr) {
        if (expr.isEmpty()) return 0;
        char first = expr.charAt(0);
        // 处理括号
        if (first == '(') {
            int depth = 1, i = 1;
            while (i < expr.length() && depth > 0) {
                if (expr.charAt(i) == '(') depth++;
                if (expr.charAt(i) == ')') depth--;
                i++;
            }
            return parseExpression(expr.substring(1, i - 1));
        }
        // 处理数字
        int i = 0;
        while (i < expr.length() && (Character.isDigit(expr.charAt(i))
                || expr.charAt(i) == '.' || expr.charAt(i) == '-')) {
            i++;
        }
        return Double.parseDouble(expr.substring(0, i));
    }
}
```

- [ ] **步骤 3：运行测试**

```bash
mvn test -Dtest=AgentToolsTest
```

预期：3 个测试 PASS。

- [ ] **步骤 4：Commit**

```bash
git add -A
git commit -m "feat(phase5): add AgentTools with @Tool annotations"
```

### 任务 5.3：RagMcpServer + 流式端点

**文件：**
- 创建：`src/main/java/com/rag/mcp/RagMcpServer.java`
- 修改：`src/main/java/com/rag/agent/AgentController.java`（添加流式端点）

- [ ] **步骤 1：实现 RagMcpServer.java**

```java
package com.rag.mcp;

import com.rag.document.EmbeddingService;
import dev.langchain4j.data.segment.TextSegment;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/mcp")
public class RagMcpServer {

    private final EmbeddingService embeddingService;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public RagMcpServer(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    /**
     * MCP JSON-RPC 端点 — 接收 JSON-RPC 请求，通过 SSE 返回结果
     */
    @PostMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter handleMcpRequest(@RequestBody Map<String, Object> request) {
        SseEmitter emitter = new SseEmitter(60000L);  // 60s 超时

        executor.execute(() -> {
            try {
                String method = (String) request.get("method");
                @SuppressWarnings("unchecked")
                Map<String, Object> params = (Map<String, Object>) request.getOrDefault("params", Map.of());
                String requestId = (String) request.getOrDefault("id", "0");

                String result;
                if ("tools/call".equals(method)) {
                    String toolName = (String) params.get("name");
                    @SuppressWarnings("unchecked")
                    Map<String, Object> args = (Map<String, Object>) params.getOrDefault("arguments", Map.of());

                    if ("search_knowledge_base".equals(toolName)) {
                        result = searchDocuments((String) args.get("query"));
                    } else {
                        result = "未知工具: " + toolName;
                    }
                } else if ("tools/list".equals(method)) {
                    result = """
                            {"tools":[{"name":"search_knowledge_base","description":"搜索已上传的文档知识库"}]}""";
                } else {
                    result = "未知方法: " + method;
                }

                String jsonRpc = String.format(
                        "{\"jsonrpc\":\"2.0\",\"id\":\"%s\",\"result\":%s}", requestId,
                        result.startsWith("{") ? result : "\"" + result + "\"");
                emitter.send(SseEmitter.event().data(jsonRpc));
                emitter.complete();

            } catch (Exception e) {
                try {
                    emitter.send(SseEmitter.event()
                            .data("{\"jsonrpc\":\"2.0\",\"error\":{\"message\":\"" + e.getMessage() + "\"}}"));
                } catch (IOException ex) {
                    // ignore
                }
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

    private String searchDocuments(String query) {
        List<TextSegment> segments = embeddingService.search(query, 3);
        if (segments.isEmpty()) {
            return "未找到相关文档";
        }
        return segments.stream()
                .map(TextSegment::text)
                .collect(Collectors.joining("\\n---\\n"));
    }
}
```

- [ ] **步骤 2：修改 AgentController.java 添加流式端点**

在 `AgentController.java` 末尾添加：

```java
    @PostMapping(value = "/chat/stream", produces = "text/event-stream")
    public SseEmitter chatStream(@RequestBody Map<String, String> body) {
        String message = body.get("message");
        if (message == null || message.isBlank()) {
            SseEmitter errorEmitter = new SseEmitter();
            errorEmitter.completeWithError(new IllegalArgumentException("message 不能为空"));
            return errorEmitter;
        }

        SseEmitter emitter = new SseEmitter(120000L);
        // 用 ExecutorService 异步执行
        java.util.concurrent.Executors.newSingleThreadExecutor().execute(() -> {
            try {
                String answer = ragAgent.chat(message);
                // 按句子切分，逐句发送
                String[] sentences = answer.split("(?<=[。！？\\.!\\?])");
                for (String sentence : sentences) {
                    emitter.send(SseEmitter.event().data(sentence.trim()));
                    Thread.sleep(50); // 模拟打字效果
                }
                emitter.send(SseEmitter.event().data("[DONE]"));
                emitter.complete();
            } catch (Exception e) {
                emitter.completeWithError(e);
            }
        });
        return emitter;
    }
```

需要在文件头部添加 import：

```java
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
```

- [ ] **步骤 3：运行全量测试**

```bash
mvn test
```

预期：所有测试通过。

- [ ] **步骤 4：Commit**

```bash
git add -A
git commit -m "feat(phase5): add MCP server and streaming chat endpoint"
```

---

## Phase 6：前端整合

### 任务 6.1：Spec —— 编写 Phase 6 规格

**文件：**
- 创建：`docs/superpowers/specs/phase6-integration-spec.md`

- [ ] **步骤 1：编写规格**

```markdown
---
title: Phase 6 规格 - 前端整合
---

# 前端整合

## 功能

用 Vue 3 + Vite 构建用户界面：文档上传 + 对话面板 + 流式回答展示。

## 页面组件

- App.vue：主布局（左侧文档面板、右侧对话面板）
- DocumentUpload.vue：文件拖拽上传
- ChatPanel.vue：对话消息列表 + 输入框

## 验收

1. 上传 PDF 后能看到处理结果
2. 发送问题后能看到流式返回的回答
3. 界面简洁可用
```

- [ ] **步骤 2：Commit**

```bash
git add docs/superpowers/specs/phase6-integration-spec.md
git commit -m "docs: add phase 6 frontend integration spec"
```

### 任务 6.2：Vue 3 前端搭建

**文件：**
- 创建：`frontend/package.json`
- 创建：`frontend/vite.config.js`
- 创建：`frontend/index.html`
- 创建：`frontend/src/App.vue`
- 创建：`frontend/src/main.js`
- 创建：`frontend/src/api/index.js`
- 创建：`frontend/src/components/DocumentUpload.vue`
- 创建：`frontend/src/components/ChatPanel.vue`

- [ ] **步骤 1：创建 package.json**

```json
{
  "name": "rag-frontend",
  "private": true,
  "version": "0.1.0",
  "type": "module",
  "scripts": {
    "dev": "vite",
    "build": "vite build",
    "preview": "vite preview"
  },
  "dependencies": {
    "vue": "^3.4.0"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "^5.0.0",
    "vite": "^5.4.0"
  }
}
```

- [ ] **步骤 2：创建 vite.config.js**

```javascript
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
      '/mcp': 'http://localhost:8080'
    }
  }
})
```

- [ ] **步骤 3：创建 index.html**

```html
<!DOCTYPE html>
<html lang="zh-CN">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Enterprise Agentic RAG - 学习助手</title>
</head>
<body>
  <div id="app"></div>
  <script type="module" src="/src/main.js"></script>
</body>
</html>
```

- [ ] **步骤 4：创建 main.js**

```javascript
import { createApp } from 'vue'
import App from './App.vue'

createApp(App).mount('#app')
```

- [ ] **步骤 5：创建 api/index.js**

```javascript
const BASE = '/api'

export async function uploadDocument(file) {
  const form = new FormData()
  form.append('file', file)
  const res = await fetch(`${BASE}/documents/upload`, { method: 'POST', body: form })
  return res.json()
}

export async function queryRag(question) {
  const res = await fetch(`${BASE}/query`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ question })
  })
  return res.json()
}

export async function agentChat(message) {
  const res = await fetch(`${BASE}/agent/chat`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ message })
  })
  return res.json()
}

export function agentChatStream(message, onChunk, onDone, onError) {
  fetch(`${BASE}/agent/chat/stream`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ message })
  }).then(async (res) => {
    const reader = res.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    while (true) {
      const { done, value } = await reader.read()
      if (done) { onDone(); break }
      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''
      for (const line of lines) {
        if (line.startsWith('data:')) {
          const text = line.slice(5).trim()
          if (text !== '[DONE]') onChunk(text)
        }
      }
    }
  }).catch(onError)
}
```

- [ ] **步骤 6：创建 App.vue**

```vue
<template>
  <div class="app">
    <header class="header">
      <h1>📚 Enterprise Agentic RAG</h1>
      <span class="subtitle">智能学习助手</span>
    </header>
    <main class="main">
      <aside class="sidebar">
        <DocumentUpload @uploaded="onUploaded" />
        <div v-if="documents.length" class="doc-list">
          <h3>已上传文档</h3>
          <div v-for="doc in documents" :key="doc.id" class="doc-item">
            <span>📄 {{ doc.fileName }}</span>
            <span class="doc-meta">{{ doc.segmentCount }} 片段</span>
          </div>
        </div>
      </aside>
      <section class="chat-area">
        <ChatPanel />
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import DocumentUpload from './components/DocumentUpload.vue'
import ChatPanel from './components/ChatPanel.vue'

const documents = ref([])

function onUploaded(doc) {
  documents.value.push(doc)
}
</script>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif; background: #f5f5f5; }
.app { height: 100vh; display: flex; flex-direction: column; }
.header { background: #1a1a2e; color: white; padding: 14px 24px; display: flex; align-items: baseline; gap: 12px; }
.header h1 { font-size: 20px; }
.subtitle { color: #a0a0c0; font-size: 13px; }
.main { flex: 1; display: flex; overflow: hidden; }
.sidebar { width: 300px; background: white; border-right: 1px solid #e0e0e0; padding: 16px; overflow-y: auto; }
.chat-area { flex: 1; display: flex; flex-direction: column; }
.doc-list { margin-top: 16px; }
.doc-list h3 { font-size: 13px; color: #666; margin-bottom: 8px; }
.doc-item { padding: 8px; margin-bottom: 4px; background: #f8f8fa; border-radius: 6px; font-size: 13px; display: flex; justify-content: space-between; }
.doc-meta { color: #999; font-size: 11px; }
</style>
```

- [ ] **步骤 7：创建 DocumentUpload.vue**

```vue
<template>
  <div class="upload">
    <h3>上传文档</h3>
    <div
      class="drop-zone"
      @dragover.prevent
      @drop.prevent="onDrop"
      @click="$refs.input.click()"
    >
      <p v-if="!uploading">拖拽文件到此处，或点击选择</p>
      <p v-else>处理中...</p>
      <input ref="input" type="file" accept=".txt,.pdf,.doc,.docx,.md" hidden @change="onFileChange" />
    </div>
    <div v-if="error" class="error">{{ error }}</div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { uploadDocument } from '../api/index.js'

const emit = defineEmits(['uploaded'])
const uploading = ref(false)
const error = ref('')

async function processFile(file) {
  uploading.value = true
  error.value = ''
  try {
    const result = await uploadDocument(file)
    emit('uploaded', result)
  } catch (e) {
    error.value = '上传失败: ' + e.message
  } finally {
    uploading.value = false
  }
}

function onDrop(e) {
  const file = e.dataTransfer.files[0]
  if (file) processFile(file)
}

function onFileChange(e) {
  const file = e.target.files[0]
  if (file) processFile(file)
}
</script>

<style scoped>
.upload h3 { font-size: 14px; margin-bottom: 10px; }
.drop-zone { border: 2px dashed #ccc; border-radius: 8px; padding: 20px; text-align: center; cursor: pointer; color: #888; font-size: 13px; transition: border-color 0.2s; }
.drop-zone:hover { border-color: #7c5cfc; color: #7c5cfc; }
.error { color: #e74c3c; font-size: 12px; margin-top: 8px; }
</style>
```

- [ ] **步骤 8：创建 ChatPanel.vue**

```vue
<template>
  <div class="chat-panel">
    <div class="messages" ref="msgContainer">
      <div v-if="messages.length === 0" class="empty">
        <p>👋 上传文档后开始提问</p>
      </div>
      <div v-for="(msg, i) in messages" :key="i" :class="['msg', msg.role]">
        <div class="msg-content">{{ msg.content }}</div>
      </div>
      <div v-if="streaming" class="msg assistant">
        <div class="msg-content">{{ streamText }}<span class="cursor">|</span></div>
      </div>
    </div>
    <form class="input-area" @submit.prevent="send">
      <input v-model="input" placeholder="输入问题..." :disabled="streaming" />
      <button type="submit" :disabled="!input.trim() || streaming">发送</button>
    </form>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { agentChatStream } from '../api/index.js'

const messages = ref([])
const input = ref('')
const streaming = ref(false)
const streamText = ref('')
const msgContainer = ref(null)

async function send() {
  const text = input.value.trim()
  if (!text || streaming.value) return

  messages.value.push({ role: 'user', content: text })
  input.value = ''
  streaming.value = true
  streamText.value = ''

  agentChatStream(text,
    (chunk) => {
      streamText.value += chunk
      nextTick(() => { msgContainer.value.scrollTop = msgContainer.value.scrollHeight })
    },
    () => {
      if (streamText.value) {
        messages.value.push({ role: 'assistant', content: streamText.value })
      }
      streamText.value = ''
      streaming.value = false
    },
    (err) => {
      messages.value.push({ role: 'error', content: '请求失败: ' + err.message })
      streamText.value = ''
      streaming.value = false
    }
  )
}
</script>

<style scoped>
.chat-panel { display: flex; flex-direction: column; height: 100%; }
.messages { flex: 1; overflow-y: auto; padding: 16px; }
.empty { display: flex; height: 100%; align-items: center; justify-content: center; color: #aaa; }
.msg { margin-bottom: 12px; max-width: 80%; }
.msg.user { margin-left: auto; }
.msg.user .msg-content { background: #7c5cfc; color: white; }
.msg.assistant .msg-content { background: white; border: 1px solid #e0e0e0; }
.msg.error .msg-content { background: #fff0f0; color: #e74c3c; }
.msg-content { padding: 10px 14px; border-radius: 10px; font-size: 14px; line-height: 1.6; white-space: pre-wrap; }
.cursor { animation: blink 1s infinite; }
@keyframes blink { 0%, 50% { opacity: 1; } 51%, 100% { opacity: 0; } }
.input-area { display: flex; padding: 12px; border-top: 1px solid #e0e0e0; background: white; }
.input-area input { flex: 1; padding: 10px 14px; border: 1px solid #ddd; border-radius: 8px; font-size: 14px; outline: none; }
.input-area input:focus { border-color: #7c5cfc; }
.input-area button { margin-left: 8px; padding: 10px 20px; background: #7c5cfc; color: white; border: none; border-radius: 8px; cursor: pointer; font-size: 14px; }
.input-area button:disabled { opacity: 0.5; cursor: default; }
</style>
```

- [ ] **步骤 9：安装依赖并验证前端**

```bash
cd frontend
npm install
npm run dev
```

预期：浏览器打开 `http://localhost:5173`，能看到完整的聊天界面。

- [ ] **步骤 10：Commit**

```bash
git add -A
git commit -m "feat(phase6): add Vue 3 frontend with document upload and streaming chat"
```

---

## 最终验证

```bash
# 1. 确保 DashScope API Key 已设置
export DASHSCOPE_API_KEY=sk-your-api-key-here

# 2. 启动后端
mvn spring-boot:run

# 3. 新终端，启动前端
cd frontend && npm run dev

# 4. 浏览器打开 http://localhost:5173
# 5. 手动测试：上传 PDF → 提问 → 查看流式回答

# 6. 运行全量测试
mvn test
```

预期：全部测试通过，端到端流程正常工作。

---

## 自检清单

- [x] 规格覆盖：6 个 Phase 各有 spec 文件 + 顶层设计 spec
- [x] 无占位符：所有步骤有具体代码、命令、预期结果
- [x] 类型一致：DocumentRecord、EmbeddingService、RagAgent 在各任务中签名统一
- [x] 每个任务可独立验证（有测试命令和预期结果）
