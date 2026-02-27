package com.aiplatform.codereview.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ai.provider")
public record AiProviderProperties(
        String baseUrl,
        String apiKey,
        String model,
        int connectTimeoutMs,
        int readTimeoutMs
) {
}
