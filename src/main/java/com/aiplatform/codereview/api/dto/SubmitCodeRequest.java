package com.aiplatform.codereview.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubmitCodeRequest(
        @NotBlank String language,
        @NotBlank @Size(max = 500000) String code
) {
}
