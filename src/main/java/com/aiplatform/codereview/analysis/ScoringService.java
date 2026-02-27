package com.aiplatform.codereview.analysis;

import com.aiplatform.codereview.domain.IssueSeverity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ScoringService {

    public int maintainability(List<DetectedIssue> staticIssues, AiReviewResponse ai) {
        int penalty = penalty(staticIssues, "Long Method", "Nested Complexity", "Large Class");
        return clamp((ai.maintainabilityScore() != null ? ai.maintainabilityScore() : 75) - penalty);
    }

    public int performance(List<DetectedIssue> staticIssues, AiReviewResponse ai) {
        int penalty = penalty(staticIssues, "N+1 Query Risk", "Stream Efficiency");
        return clamp((ai.performanceScore() != null ? ai.performanceScore() : 75) - penalty);
    }

    public int security(List<DetectedIssue> staticIssues, AiReviewResponse ai) {
        int penalty = penalty(staticIssues, "Exception Handling", "Null Safety");
        return clamp((ai.securityScore() != null ? ai.securityScore() : 75) - penalty);
    }

    public int overall(int maintainability, int performance, int security) {
        return clamp((maintainability + performance + security) / 3);
    }

    private int penalty(List<DetectedIssue> staticIssues, String... categories) {
        int penalty = 0;
        for (DetectedIssue issue : staticIssues) {
            for (String category : categories) {
                if (category.equals(issue.category())) {
                    penalty += switch (issue.severity()) {
                        case HIGH -> 12;
                        case MEDIUM -> 7;
                        case LOW -> 3;
                    };
                }
            }
        }
        return penalty;
    }

    private int clamp(int value) {
        return Math.max(0, Math.min(value, 100));
    }
}
