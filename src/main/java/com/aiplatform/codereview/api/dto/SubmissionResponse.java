package com.aiplatform.codereview.api.dto;

import java.time.Instant;

public record SubmissionResponse(
        Long submissionId,
        Integer version,
        String status,
        Instant createdAt
) {
}
