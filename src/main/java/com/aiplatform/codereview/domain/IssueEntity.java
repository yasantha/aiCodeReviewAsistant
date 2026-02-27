package com.aiplatform.codereview.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "issue")
public class IssueEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private ReviewResult reviewResult;

    @Column(nullable = false, length = 50)
    private String source;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private IssueSeverity severity;

    @Column(nullable = false, length = 120)
    private String category;

    @Column(nullable = false, length = 1500)
    private String description;

    @Column(length = 1500)
    private String suggestion;

    @Lob
    @Column(columnDefinition = "TEXT")
    private String suggestedCode;
}
