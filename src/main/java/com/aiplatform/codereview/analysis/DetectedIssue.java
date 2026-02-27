package com.aiplatform.codereview.analysis;

import com.aiplatform.codereview.domain.IssueSeverity;

public record DetectedIssue(
        String source,
        IssueSeverity severity,
        String category,
        String description,
        String suggestion,
        String suggestedCode
) {
}
