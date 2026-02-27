package com.aiplatform.codereview.analysis;

import java.util.List;

public record AiReviewResponse(
        List<AiReviewIssue> issues,
        Integer maintainabilityScore,
        Integer performanceScore,
        Integer securityScore,
        Integer score,
        String severity,
        String errorMessage
) {
}
