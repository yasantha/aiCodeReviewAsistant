package com.aiplatform.codereview.analysis;

import com.aiplatform.codereview.config.AiProviderProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AiAnalysisService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final AiProviderProperties properties;

    public AiAnalysisService(RestTemplate restTemplate, ObjectMapper objectMapper, AiProviderProperties properties) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
        this.properties = properties;
    }

    public AiReviewResponse analyze(String language, String code) {
        if (properties.apiKey() == null || properties.apiKey().isBlank()) {
            return new AiReviewResponse(
                    List.of(),
                    70,
                    70,
                    70,
                    70,
                    "LOW",
                    "AI API key missing. Set ai.provider.api-key."
            );
        }

        String prompt = buildPrompt(language, code);
        try {
            Map<String, Object> body = Map.of(
                    "model", properties.model(),
                    "messages", List.of(
                            Map.of("role", "system", "content", "You are a senior Java architect and secure code reviewer."),
                            Map.of("role", "user", "content", prompt)
                    ),
                    "temperature", 0.1
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(properties.apiKey());

            JsonNode response = restTemplate.postForObject(
                    properties.baseUrl() + "/chat/completions",
                    new HttpEntity<>(body, headers),
                    JsonNode.class
            );
            String content = response.path("choices").path(0).path("message").path("content").asText("{}");
            return parse(content);
        } catch (Exception ex) {
            String detail = summarizeError(ex);
            return new AiReviewResponse(
                    List.of(new AiReviewIssue(
                            "AI Error",
                            "LOW",
                            "AI provider failed to respond. Fallback result generated. Reason: " + detail,
                            "Retry analysis when AI service is available.",
                            null
                    )),
                    65,
                    65,
                    65,
                    65,
                    "LOW",
                    detail
            );
        }
    }

    private String buildPrompt(String language, String code) {
        return """
               Review the following %s code.

               Evaluate:
               1. Clean code
               2. Performance
               3. Security
               4. Concurrency risks
               5. Spring best practices

               Return strict JSON only in this schema:
               {
                 "issues": [
                   {
                     "category": "string",
                     "severity": "LOW|MEDIUM|HIGH",
                     "description": "string",
                     "suggestion": "string",
                     "suggestedCode": "string|null"
                   }
                 ],
                 "maintainabilityScore": 0,
                 "performanceScore": 0,
                 "securityScore": 0,
                 "score": 0,
                 "severity": "LOW|MEDIUM|HIGH"
               }

               Code:
               %s
               """.formatted(language, code);
    }

    private AiReviewResponse parse(String content) {
        try {
            JsonNode node = objectMapper.readTree(content);
            List<AiReviewIssue> issues = new ArrayList<>();
            for (JsonNode issueNode : node.path("issues")) {
                issues.add(new AiReviewIssue(
                        issueNode.path("category").asText("General"),
                        issueNode.path("severity").asText("LOW"),
                        issueNode.path("description").asText("No details"),
                        issueNode.path("suggestion").asText("No suggestion"),
                        issueNode.path("suggestedCode").isNull() ? null : issueNode.path("suggestedCode").asText(null)
                ));
            }

            return new AiReviewResponse(
                    issues,
                    node.path("maintainabilityScore").asInt(70),
                    node.path("performanceScore").asInt(70),
                    node.path("securityScore").asInt(70),
                    node.path("score").asInt(70),
                    node.path("severity").asText("LOW"),
                    null
            );
        } catch (Exception e) {
            return new AiReviewResponse(List.of(), 70, 70, 70, 70, "LOW", "Failed to parse AI JSON response");
        }
    }

    private String summarizeError(Exception ex) {
        if (ex instanceof RestClientResponseException rce) {
            String body = rce.getResponseBodyAsString();
            if (body != null && !body.isBlank()) {
                String compact = body.replaceAll("\\s+", " ");
                return "HTTP " + rce.getRawStatusCode() + " - " + compact.substring(0, Math.min(300, compact.length()));
            }
            return "HTTP " + rce.getRawStatusCode() + " - " + rce.getStatusText();
        }
        String message = ex.getMessage();
        if (message == null || message.isBlank()) {
            return ex.getClass().getSimpleName();
        }
        return message.substring(0, Math.min(300, message.length()));
    }
}
