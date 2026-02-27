package com.aiplatform.codereview.analysis;

public record AiReviewIssue(
        String category,
        String severity,
        String description,
        String suggestion,
        String suggestedCode
) {
}
