package com.rag.eval;

import java.util.List;

public record EvaluationResult(
        Metrics metrics,
        List<QueryDetail> details
) {
    public record Metrics(double hitRate, double recall, double mrr, double ndcg) {}
    public record QueryDetail(String query, List<String> retrieved, List<String> relevant,
                               boolean hit, double reciprocalRank, int totalRelevant, int retrievedRelevant) {}
}
