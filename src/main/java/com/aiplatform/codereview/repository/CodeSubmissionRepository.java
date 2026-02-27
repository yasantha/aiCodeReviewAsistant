package com.aiplatform.codereview.repository;

import com.aiplatform.codereview.domain.CodeSubmission;
import com.aiplatform.codereview.domain.ProjectEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CodeSubmissionRepository extends JpaRepository<CodeSubmission, Long> {
    List<CodeSubmission> findByProjectOrderByVersionNumberDesc(ProjectEntity project);
    Optional<CodeSubmission> findTopByProjectOrderByVersionNumberDesc(ProjectEntity project);
}
