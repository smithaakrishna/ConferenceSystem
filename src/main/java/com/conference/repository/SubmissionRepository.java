package com.conference.repository;

import com.conference.entity.Submission;
import com.conference.entity.User;
import com.conference.entity.Conference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    
    Page<Submission> findByAuthor(User author, Pageable pageable);
    
    Page<Submission> findByConference(Conference conference, Pageable pageable);
    
    Page<Submission> findByConferenceAndStatus(Conference conference, Submission.SubmissionStatus status, Pageable pageable);
    
    List<Submission> findByAuthorAndConference(User author, Conference conference);
    
    Page<Submission> findByStatus(Submission.SubmissionStatus status, Pageable pageable);
    
    long countByConferenceAndStatus(Conference conference, Submission.SubmissionStatus status);
    
    long countByAuthorAndConference(User author, Conference conference);
}
