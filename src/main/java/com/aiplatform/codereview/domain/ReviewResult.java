package com.aiplatform.codereview.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "review_result")
public class ReviewResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false, fetch = FetchType.LAZY)
    private CodeSubmission submission;

    @Column(nullable = false)
    private Integer maintainabilityScore;

    @Column(nullable = false)
    private Integer performanceScore;

    @Column(nullable = false)
    private Integer securityScore;

    @Column(nullable = false)
    private Integer overallRating;

    @Column(length = 20)
    private String aiSeverity;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
