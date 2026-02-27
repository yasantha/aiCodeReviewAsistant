package com.aiplatform.codereview.service;

import com.aiplatform.codereview.api.dto.SubmissionResponse;
import com.aiplatform.codereview.common.ForbiddenException;
import com.aiplatform.codereview.api.dto.SubmitCodeRequest;
import com.aiplatform.codereview.common.NotFoundException;
import com.aiplatform.codereview.domain.CodeSubmission;
import com.aiplatform.codereview.domain.ProjectEntity;
import com.aiplatform.codereview.domain.UserAccount;
import com.aiplatform.codereview.repository.CodeSubmissionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SubmissionService {

    private final CodeSubmissionRepository submissionRepository;
    private final ReviewProcessingService reviewProcessingService;

    public SubmissionService(CodeSubmissionRepository submissionRepository,
                             ReviewProcessingService reviewProcessingService) {
        this.submissionRepository = submissionRepository;
        this.reviewProcessingService = reviewProcessingService;
    }

    @Transactional
    public SubmissionResponse submit(ProjectEntity project, UserAccount user, SubmitCodeRequest request) {
        int nextVersion = submissionRepository.findTopByProjectOrderByVersionNumberDesc(project)
                .map(s -> s.getVersionNumber() + 1)
                .orElse(1);

        CodeSubmission submission = new CodeSubmission();
        submission.setProject(project);
        submission.setSubmittedBy(user);
        submission.setVersionNumber(nextVersion);
        submission.setLanguage(request.language());
        submission.setCodeContent(request.code());
        submissionRepository.save(submission);

        reviewProcessingService.processSubmission(submission.getId());
        return new SubmissionResponse(submission.getId(), submission.getVersionNumber(), submission.getStatus().name(), submission.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public CodeSubmission requireSubmission(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Submission not found"));
    }

    @Transactional(readOnly = true)
    public CodeSubmission requireOwnedSubmission(Long id, Long ownerId) {
        CodeSubmission submission = submissionRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Submission not found"));
        Long projectOwnerId = submission.getProject().getOwner().getId();
        if (!projectOwnerId.equals(ownerId)) {
            throw new ForbiddenException("Not allowed to access this submission");
        }
        return submission;
    }

    @Transactional(readOnly = true)
    public List<SubmissionResponse> history(ProjectEntity project) {
        return submissionRepository.findByProjectOrderByVersionNumberDesc(project).stream()
                .map(s -> new SubmissionResponse(s.getId(), s.getVersionNumber(), s.getStatus().name(), s.getCreatedAt()))
                .toList();
    }
}
