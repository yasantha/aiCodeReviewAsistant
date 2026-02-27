package com.aiplatform.codereview.api.dto;

public record IssueResponse(
        String source,
        String severity,
        String category,
        String description,
        String suggestion,
        String suggestedCode
) {
}
