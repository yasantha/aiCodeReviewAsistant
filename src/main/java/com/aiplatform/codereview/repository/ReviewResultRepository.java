package com.aiplatform.codereview.repository;

import com.aiplatform.codereview.domain.CodeSubmission;
import com.aiplatform.codereview.domain.ReviewResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReviewResultRepository extends JpaRepository<ReviewResult, Long> {
    Optional<ReviewResult> findBySubmission(CodeSubmission submission);
}
