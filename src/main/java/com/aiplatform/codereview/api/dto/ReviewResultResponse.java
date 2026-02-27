package com.aiplatform.codereview.api.dto;

import java.time.Instant;
import java.util.List;

public record ReviewResultResponse(
        Long submissionId,
        String submissionStatus,
        Integer maintainabilityScore,
        Integer performanceScore,
        Integer securityScore,
        Integer overallRating,
        String aiSeverity,
        Instant createdAt,
        List<IssueResponse> issues
) {
}
