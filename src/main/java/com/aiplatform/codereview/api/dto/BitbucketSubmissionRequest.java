package com.aiplatform.codereview.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BitbucketSubmissionRequest(
        @NotBlank String repoUrl,
        @Size(max = 120) String branch,
        @Size(max = 300) String subPath,
        @Size(max = 120) String username,
        @Size(max = 300) String appPassword
) {
}
