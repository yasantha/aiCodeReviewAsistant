package com.aiplatform.codereview.repository;

import com.aiplatform.codereview.domain.ProjectEntity;
import com.aiplatform.codereview.domain.UserAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProjectRepository extends JpaRepository<ProjectEntity, Long> {
    List<ProjectEntity> findByOwner(UserAccount owner);
}
