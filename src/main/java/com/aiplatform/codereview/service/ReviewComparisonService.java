package com.aiplatform.codereview.service;

import com.aiplatform.codereview.api.dto.ReviewComparisonResponse;
import com.aiplatform.codereview.common.NotFoundException;
import com.aiplatform.codereview.repository.CodeSubmissionRepository;
import com.aiplatform.codereview.repository.ReviewResultRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewComparisonService {

    private final CodeSubmissionRepository submissionRepository;
    private final ReviewResultRepository reviewRepository;

    public ReviewComparisonService(CodeSubmissionRepository submissionRepository, ReviewResultRepository reviewRepository) {
        this.submissionRepository = submissionRepository;
        this.reviewRepository = reviewRepository;
    }

    @Transactional(readOnly = true)
    public ReviewComparisonResponse compare(Long fromSubmissionId, Long toSubmissionId) {
        var from = submissionRepository.findById(fromSubmissionId)
                .orElseThrow(() -> new NotFoundException("From submission not found"));
        var to = submissionRepository.findById(toSubmissionId)
                .orElseThrow(() -> new NotFoundException("To submission not found"));

        var fromReview = reviewRepository.findBySubmission(from)
                .orElseThrow(() -> new NotFoundException("Review missing for from submission"));
        var toReview = reviewRepository.findBySubmission(to)
                .orElseThrow(() -> new NotFoundException("Review missing for to submission"));

        return new ReviewComparisonResponse(
                fromSubmissionId,
                toSubmissionId,
                toReview.getMaintainabilityScore() - fromReview.getMaintainabilityScore(),
                toReview.getPerformanceScore() - fromReview.getPerformanceScore(),
                toReview.getSecurityScore() - fromReview.getSecurityScore(),
                toReview.getOverallRating() - fromReview.getOverallRating()
        );
    }
}
