package com.aiplatform.codereview.api.dto;

public record ReviewComparisonResponse(
        Long fromSubmissionId,
        Long toSubmissionId,
        Integer maintainabilityDelta,
        Integer performanceDelta,
        Integer securityDelta,
        Integer overallDelta
) {
}
