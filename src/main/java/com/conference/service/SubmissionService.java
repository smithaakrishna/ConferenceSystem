package com.conference.service;

import com.conference.entity.Submission;
import com.conference.entity.User;
import com.conference.entity.Conference;
import com.conference.repository.SubmissionRepository;
import com.conference.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SubmissionService {
    
    @Autowired
    private SubmissionRepository submissionRepository;
    
    @Transactional
    public Submission submitPaper(Submission submission) {
        return submissionRepository.save(submission);
    }
    
    public Submission getSubmissionById(Long id) {
        return submissionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found"));
    }
    
    @Transactional
    public Submission updateSubmission(Long id, Submission updatedSubmission) {
        Submission submission = getSubmissionById(id);
        
        submission.setTitle(updatedSubmission.getTitle());
        submission.setAbstract_(updatedSubmission.getAbstract_());
        submission.setKeywords(updatedSubmission.getKeywords());
        submission.setFilePath(updatedSubmission.getFilePath());
        submission.setFileType(updatedSubmission.getFileType());
        submission.setTrackAssignment(updatedSubmission.getTrackAssignment());
        
        return submissionRepository.save(submission);
    }
    
    @Transactional
    public void withdrawSubmission(Long id) {
        Submission submission = getSubmissionById(id);
        submission.setStatus(Submission.SubmissionStatus.WITHDRAWN);
        submissionRepository.save(submission);
    }
    
    public Page<Submission> getSubmissionsByAuthor(User author, Pageable pageable) {
        return submissionRepository.findByAuthor(author, pageable);
    }
    
    public Page<Submission> getSubmissionsByConference(Conference conference, Pageable pageable) {
        return submissionRepository.findByConference(conference, pageable);
    }
    
    public Page<Submission> getSubmissionsByConferenceAndStatus(Conference conference, Submission.SubmissionStatus status, Pageable pageable) {
        return submissionRepository.findByConferenceAndStatus(conference, status, pageable);
    }
    
    public List<Submission> getSubmissionsByAuthorAndConference(User author, Conference conference) {
        return submissionRepository.findByAuthorAndConference(author, conference);
    }
    
    @Transactional
    public void approveSubmission(Long id, String reviewerComments) {
        Submission submission = getSubmissionById(id);
        submission.setStatus(Submission.SubmissionStatus.APPROVED);
        submission.setReviewerComments(reviewerComments);
        submissionRepository.save(submission);
    }
    
    @Transactional
    public void rejectSubmission(Long id, String reviewerComments) {
        Submission submission = getSubmissionById(id);
        submission.setStatus(Submission.SubmissionStatus.REJECTED);
        submission.setReviewerComments(reviewerComments);
        submissionRepository.save(submission);
    }
    
    @Transactional
    public void startReview(Long id) {
        Submission submission = getSubmissionById(id);
        submission.setStatus(Submission.SubmissionStatus.UNDER_REVIEW);
        submissionRepository.save(submission);
    }
    
    public Page<Submission> getPendingSubmissions(Pageable pageable) {
        return submissionRepository.findByStatus(Submission.SubmissionStatus.PENDING, pageable);
    }
    
    public long getSubmissionCountByConferenceAndStatus(Conference conference, Submission.SubmissionStatus status) {
        return submissionRepository.countByConferenceAndStatus(conference, status);
    }
}
