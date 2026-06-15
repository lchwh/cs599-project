package com.rag.eval;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/eval")
public class EvaluationController {

    private static final Logger log = LoggerFactory.getLogger(EvaluationController.class);

    private final EvaluationService evaluationService;

    public EvaluationController(EvaluationService evaluationService) {
        this.evaluationService = evaluationService;
    }

    @PostMapping("/run")
    public ResponseEntity<EvaluationResult> run(@RequestBody EvaluationRequest request) {
        log.info("Running evaluation: {} queries, topK={}", request.testCases().size(), request.topK());
        EvaluationResult result = evaluationService.evaluate(request);
        log.info("Evaluation complete: hitRate={}, recall={}, mrr={}, ndcg={}",
                result.metrics().hitRate(), result.metrics().recall(),
                result.metrics().mrr(), result.metrics().ndcg());
        return ResponseEntity.ok(result);
    }
}
