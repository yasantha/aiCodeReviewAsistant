package com.aiplatform.codereview.repository;

import com.aiplatform.codereview.domain.AiRequestLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AiRequestLogRepository extends JpaRepository<AiRequestLog, Long> {
}
