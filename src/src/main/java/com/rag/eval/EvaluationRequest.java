package com.rag.eval;

import java.util.List;

public record EvaluationRequest(
        int topK,
        List<TestCase> testCases
) {
    public record TestCase(String query, List<String> relevantSegments, List<String> documents) {}
}
