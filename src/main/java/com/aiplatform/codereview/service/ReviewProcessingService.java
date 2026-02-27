package com.aiplatform.codereview.service;

import com.aiplatform.codereview.analysis.AiAnalysisService;
import com.aiplatform.codereview.analysis.ScoringService;
import com.aiplatform.codereview.analysis.StaticAnalysisService;
import com.aiplatform.codereview.domain.*;
import com.aiplatform.codereview.repository.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReviewProcessingService {

    private final CodeSubmissionRepository submissionRepository;
    private final ReviewResultRepository reviewResultRepository;
    private final IssueRepository issueRepository;
    private final AiRequestLogRepository aiRequestLogRepository;
    private final StaticAnalysisService staticAnalysisService;
    private final AiAnalysisService aiAnalysisService;
    private final ScoringService scoringService;

    public ReviewProcessingService(CodeSubmissionRepository submissionRepository,
                                   ReviewResultRepository reviewResultRepository,
                                   IssueRepository issueRepository,
                                   AiRequestLogRepository aiRequestLogRepository,
                                   StaticAnalysisService staticAnalysisService,
                                   AiAnalysisService aiAnalysisService,
                                   ScoringService scoringService) {
        this.submissionRepository = submissionRepository;
        this.reviewResultRepository = reviewResultRepository;
        this.issueRepository = issueRepository;
        this.aiRequestLogRepository = aiRequestLogRepository;
        this.staticAnalysisService = staticAnalysisService;
        this.aiAnalysisService = aiAnalysisService;
        this.scoringService = scoringService;
    }

    @Async
    @Transactional
    public void processSubmission(Long submissionId) {
        CodeSubmission submission = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found"));

        AiRequestLog requestLog = new AiRequestLog();
        requestLog.setSubmission(submission);
        requestLog.setStatus("PENDING");
        requestLog.setPromptExcerpt(submission.getCodeContent().substring(0, Math.min(500, submission.getCodeContent().length())));
        aiRequestLogRepository.save(requestLog);

        try {
            var staticIssues = staticAnalysisService.analyzeJava(submission.getCodeContent());
            var aiResponse = aiAnalysisService.analyze(submission.getLanguage(), submission.getCodeContent());

            int maintainability = scoringService.maintainability(staticIssues, aiResponse);
            int performance = scoringService.performance(staticIssues, aiResponse);
            int security = scoringService.security(staticIssues, aiResponse);
            int overall = scoringService.overall(maintainability, performance, security);

            ReviewResult reviewResult = new ReviewResult();
            reviewResult.setSubmission(submission);
            reviewResult.setMaintainabilityScore(maintainability);
            reviewResult.setPerformanceScore(performance);
            reviewResult.setSecurityScore(security);
            reviewResult.setOverallRating(overall);
            reviewResult.setAiSeverity(aiResponse.severity());
            reviewResultRepository.save(reviewResult);

            List<IssueEntity> allIssues = new ArrayList<>();
            for (var issue : staticIssues) {
                IssueEntity entity = new IssueEntity();
                entity.setReviewResult(reviewResult);
                entity.setSource(issue.source());
                entity.setSeverity(issue.severity());
                entity.setCategory(issue.category());
                entity.setDescription(issue.description());
                entity.setSuggestion(issue.suggestion());
                entity.setSuggestedCode(issue.suggestedCode());
                allIssues.add(entity);
            }
            for (var issue : aiResponse.issues()) {
                IssueEntity entity = new IssueEntity();
                entity.setReviewResult(reviewResult);
                entity.setSource("AI");
                entity.setSeverity(parseSeverity(issue.severity()));
                entity.setCategory(issue.category());
                entity.setDescription(issue.description());
                entity.setSuggestion(issue.suggestion());
                entity.setSuggestedCode(issue.suggestedCode());
                allIssues.add(entity);
            }
            issueRepository.saveAll(allIssues);

            submission.setStatus(SubmissionStatus.COMPLETED);
            requestLog.setStatus(aiResponse.errorMessage() == null ? "COMPLETED" : "COMPLETED_FALLBACK");
            requestLog.setResponseExcerpt("severity=" + aiResponse.severity() + ", issues=" + aiResponse.issues().size());
            requestLog.setErrorMessage(aiResponse.errorMessage());
            requestLog.setCompletedAt(Instant.now());
        } catch (Exception e) {
            submission.setStatus(SubmissionStatus.FAILED);
            requestLog.setStatus("FAILED");
            requestLog.setErrorMessage(e.getMessage());
            requestLog.setCompletedAt(Instant.now());
        }
    }

    private IssueSeverity parseSeverity(String value) {
        try {
            return IssueSeverity.valueOf(value.toUpperCase());
        } catch (Exception e) {
            return IssueSeverity.LOW;
        }
    }
}
