package com.rag.eval;

import com.rag.document.EmbeddingService;
import dev.langchain4j.data.segment.TextSegment;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class EvaluationService {

    private final EmbeddingService embeddingService;

    public EvaluationService(EmbeddingService embeddingService) {
        this.embeddingService = embeddingService;
    }

    public EvaluationResult evaluate(EvaluationRequest request) {
        List<EvaluationResult.QueryDetail> details = new ArrayList<>();
        int totalQueries = request.testCases().size();
        int hits = 0;
        double totalRecall = 0;
        double totalRR = 0;
        double totalNdcg = 0;

        for (EvaluationRequest.TestCase tc : request.testCases()) {
            List<String> retrieved = embeddingService.search(tc.query(), request.topK())
                    .stream().map(TextSegment::text).toList();
            List<String> relevant = tc.relevantSegments();

            // Hit Rate
            boolean hit = retrieved.stream().anyMatch(r ->
                    relevant.stream().anyMatch(rel -> r.contains(rel) || rel.contains(r)));
            if (hit) hits++;

            // Reciprocal Rank
            double rr = 0;
            for (int i = 0; i < retrieved.size(); i++) {
                final int idx = i;
                if (relevant.stream().anyMatch(rel ->
                        retrieved.get(idx).contains(rel) || rel.contains(retrieved.get(idx)))) {
                    rr = 1.0 / (i + 1);
                    break;
                }
            }
            totalRR += rr;

            // Recall@K: for each expected relevant item, check if any retrieved segment matches
            int retrievedRelevant = 0;
            for (String rel : relevant) {
                if (retrieved.stream().anyMatch(ret -> ret.contains(rel) || rel.contains(ret))) {
                    retrievedRelevant++;
                }
            }
            double recall = relevant.isEmpty() ? 0 : (double) retrievedRelevant / relevant.size();
            totalRecall += recall;

            // NDCG@K
            double dcg = 0;
            for (int i = 0; i < retrieved.size(); i++) {
                final int ndx = i;
                if (relevant.stream().anyMatch(rel ->
                        retrieved.get(ndx).contains(rel) || rel.contains(retrieved.get(ndx)))) {
                    dcg += 1.0 / (Math.log(i + 2) / Math.log(2));
                }
            }
            double idcg = 0;
            for (int i = 0; i < Math.min(relevant.size(), request.topK()); i++) {
                idcg += 1.0 / (Math.log(i + 2) / Math.log(2));
            }
            double ndcg = idcg == 0 ? 0 : dcg / idcg;
            totalNdcg += ndcg;

            details.add(new EvaluationResult.QueryDetail(
                    tc.query(), retrieved, relevant, hit, rr, relevant.size(), retrievedRelevant));
        }

        int n = Math.max(1, totalQueries);
        EvaluationResult.Metrics metrics = new EvaluationResult.Metrics(
                round((double) hits / n),
                round(totalRecall / n),
                round(totalRR / n),
                round(totalNdcg / n)
        );
        return new EvaluationResult(metrics, details);
    }

    private double round(double v) {
        return Math.round(v * 10000.0) / 10000.0;
    }
}
