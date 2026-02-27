package com.aiplatform.codereview.api.dto;

import java.time.Instant;

public record AiRequestLogResponse(
        Long id,
        Long submissionId,
        String status,
        Instant requestedAt,
        Instant completedAt,
        String errorMessage
) {
}
