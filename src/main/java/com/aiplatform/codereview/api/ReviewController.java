package com.aiplatform.codereview.api;

import com.aiplatform.codereview.api.dto.ReviewComparisonResponse;
import com.aiplatform.codereview.api.dto.ReviewResultResponse;
import com.aiplatform.codereview.api.dto.SubmissionResponse;
import com.aiplatform.codereview.api.dto.SubmitCodeRequest;
import com.aiplatform.codereview.api.dto.BitbucketSubmissionRequest;
import com.aiplatform.codereview.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ReviewController {

    private final CurrentUserService currentUserService;
    private final ProjectService projectService;
    private final SubmissionService submissionService;
    private final ReviewQueryService reviewQueryService;
    private final ReviewComparisonService reviewComparisonService;
    private final BitbucketImportService bitbucketImportService;

    public ReviewController(CurrentUserService currentUserService,
                            ProjectService projectService,
                            SubmissionService submissionService,
                            ReviewQueryService reviewQueryService,
                            ReviewComparisonService reviewComparisonService,
                            BitbucketImportService bitbucketImportService) {
        this.currentUserService = currentUserService;
        this.projectService = projectService;
        this.submissionService = submissionService;
        this.reviewQueryService = reviewQueryService;
        this.reviewComparisonService = reviewComparisonService;
        this.bitbucketImportService = bitbucketImportService;
    }

    @PostMapping("/projects/{projectId}/submissions")
    public SubmissionResponse submitCode(@PathVariable Long projectId, @Valid @RequestBody SubmitCodeRequest request) {
        var user = currentUserService.requireCurrentUser();
        var project = projectService.requireOwnedProject(projectId, user);
        return submissionService.submit(project, user, request);
    }

    @PostMapping("/projects/{projectId}/submissions/bitbucket")
    public SubmissionResponse submitBitbucket(@PathVariable Long projectId,
                                              @Valid @RequestBody BitbucketSubmissionRequest request) {
        var user = currentUserService.requireCurrentUser();
        var project = projectService.requireOwnedProject(projectId, user);
        String code = bitbucketImportService.loadJavaCode(request);
        return submissionService.submit(project, user, new SubmitCodeRequest("java", code));
    }

    @GetMapping("/projects/{projectId}/submissions")
    public List<SubmissionResponse> history(@PathVariable Long projectId) {
        var user = currentUserService.requireCurrentUser();
        var project = projectService.requireOwnedProject(projectId, user);
        return submissionService.history(project);
    }

    @GetMapping("/submissions/{submissionId}/review")
    public ReviewResultResponse review(@PathVariable Long submissionId) {
        var user = currentUserService.requireCurrentUser();
        var submission = submissionService.requireOwnedSubmission(submissionId, user.getId());
        return reviewQueryService.getBySubmission(submission);
    }

    @GetMapping("/reviews/compare")
    public ReviewComparisonResponse compare(@RequestParam Long fromSubmissionId, @RequestParam Long toSubmissionId) {
        var user = currentUserService.requireCurrentUser();
        submissionService.requireOwnedSubmission(fromSubmissionId, user.getId());
        submissionService.requireOwnedSubmission(toSubmissionId, user.getId());
        return reviewComparisonService.compare(fromSubmissionId, toSubmissionId);
    }
}
