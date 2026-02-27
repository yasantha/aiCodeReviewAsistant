package com.aiplatform.codereview.service;

import com.aiplatform.codereview.api.dto.IssueResponse;
import com.aiplatform.codereview.api.dto.ReviewResultResponse;
import com.aiplatform.codereview.common.NotFoundException;
import com.aiplatform.codereview.domain.CodeSubmission;
import com.aiplatform.codereview.repository.IssueRepository;
import com.aiplatform.codereview.repository.ReviewResultRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewQueryService {

    private final ReviewResultRepository reviewResultRepository;
    private final IssueRepository issueRepository;

    public ReviewQueryService(ReviewResultRepository reviewResultRepository, IssueRepository issueRepository) {
        this.reviewResultRepository = reviewResultRepository;
        this.issueRepository = issueRepository;
    }

    @Transactional(readOnly = true)
    public ReviewResultResponse getBySubmission(CodeSubmission submission) {
        if (submission.getStatus().name().equals("PENDING")) {
            return new ReviewResultResponse(
                    submission.getId(),
                    submission.getStatus().name(),
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    List.of()
            );
        }

        var review = reviewResultRepository.findBySubmission(submission)
                .orElseThrow(() -> new NotFoundException("Review not found for submission"));

        List<IssueResponse> issues = issueRepository.findByReviewResult(review).stream()
                .map(i -> new IssueResponse(
                        i.getSource(),
                        i.getSeverity().name(),
                        i.getCategory(),
                        i.getDescription(),
                        i.getSuggestion(),
                        i.getSuggestedCode()
                ))
                .toList();

        return new ReviewResultResponse(
                submission.getId(),
                submission.getStatus().name(),
                review.getMaintainabilityScore(),
                review.getPerformanceScore(),
                review.getSecurityScore(),
                review.getOverallRating(),
                review.getAiSeverity(),
                review.getCreatedAt(),
                issues
        );
    }
}
