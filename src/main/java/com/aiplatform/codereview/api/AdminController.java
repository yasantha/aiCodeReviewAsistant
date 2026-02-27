package com.aiplatform.codereview.api;

import com.aiplatform.codereview.api.dto.AiRequestLogResponse;
import com.aiplatform.codereview.repository.AiRequestLogRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AiRequestLogRepository aiRequestLogRepository;

    public AdminController(AiRequestLogRepository aiRequestLogRepository) {
        this.aiRequestLogRepository = aiRequestLogRepository;
    }

    @GetMapping("/ai-requests")
    public List<AiRequestLogResponse> aiRequestLogs() {
        return aiRequestLogRepository.findAll().stream()
                .map(log -> new AiRequestLogResponse(
                        log.getId(),
                        log.getSubmission().getId(),
                        log.getStatus(),
                        log.getRequestedAt(),
                        log.getCompletedAt(),
                        log.getErrorMessage()
                ))
                .toList();
    }
}
