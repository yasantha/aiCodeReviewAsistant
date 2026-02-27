package com.aiplatform.codereview.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "ai_request_log")
public class AiRequestLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    private CodeSubmission submission;

    @Column(nullable = false, updatable = false)
    private Instant requestedAt = Instant.now();

    private Instant completedAt;

    @Column(nullable = false, length = 20)
    private String status;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String promptExcerpt;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String responseExcerpt;

    @Column(length = 1000)
    private String errorMessage;
}
