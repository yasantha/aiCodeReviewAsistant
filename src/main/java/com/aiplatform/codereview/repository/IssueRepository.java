package com.aiplatform.codereview.repository;

import com.aiplatform.codereview.domain.IssueEntity;
import com.aiplatform.codereview.domain.ReviewResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IssueRepository extends JpaRepository<IssueEntity, Long> {
    List<IssueEntity> findByReviewResult(ReviewResult reviewResult);
}
