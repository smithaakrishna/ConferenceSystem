package com.conference.service;

import com.conference.entity.Conference;
import com.conference.entity.User;
import com.conference.repository.ConferenceRepository;
import com.conference.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ConferenceService {
    
    @Autowired
    private ConferenceRepository conferenceRepository;
    
    @Transactional
    public Conference createConference(Conference conference) {
        return conferenceRepository.save(conference);
    }
    
    public Conference getConferenceById(Long id) {
        return conferenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Conference not found"));
    }
    
    @Transactional
    public Conference updateConference(Long id, Conference updatedConference) {
        Conference conference = getConferenceById(id);
        
        if (updatedConference.getTitle() != null) conference.setTitle(updatedConference.getTitle());
        if (updatedConference.getDescription() != null) conference.setDescription(updatedConference.getDescription());
        if (updatedConference.getConferenceDate() != null) conference.setConferenceDate(updatedConference.getConferenceDate());
        if (updatedConference.getLocation() != null) conference.setLocation(updatedConference.getLocation());
        if (updatedConference.getRegistrationFee() != null) conference.setRegistrationFee(updatedConference.getRegistrationFee());
        if (updatedConference.getSubmissionFee() != null) conference.setSubmissionFee(updatedConference.getSubmissionFee());
        if (updatedConference.getSubmissionDeadline() != null) conference.setSubmissionDeadline(updatedConference.getSubmissionDeadline());
        if (updatedConference.getRegistrationDeadline() != null) conference.setRegistrationDeadline(updatedConference.getRegistrationDeadline());
        if (updatedConference.getMaxAttendees() != null) conference.setMaxAttendees(updatedConference.getMaxAttendees());
        if (updatedConference.getTracks() != null) conference.setTracks(updatedConference.getTracks());
        if (updatedConference.getStatus() != null) conference.setStatus(updatedConference.getStatus());
        
        return conferenceRepository.save(conference);
    }
    
    @Transactional
    public void deleteConference(Long id) {
        Conference conference = getConferenceById(id);
        conferenceRepository.delete(conference);
    }
    
    public Page<Conference> getAllConferences(Pageable pageable) {
        return conferenceRepository.findAll(pageable);
    }
    
    public Page<Conference> getConferencesByOrganizer(User organizer, Pageable pageable) {
        return conferenceRepository.findByOrganizer(organizer, pageable);
    }
    
    public Page<Conference> getConferencesByStatus(Conference.ConferenceStatus status, Pageable pageable) {
        return conferenceRepository.findByStatus(status, pageable);
    }
    
    public List<Conference> getActiveConferences() {
        return conferenceRepository.findByStatusOrderByConferenceDateAsc(Conference.ConferenceStatus.OPEN);
    }
    
    public Page<Conference> getActiveConferencesPaginated(Pageable pageable) {
        return conferenceRepository.findActiveConferences(LocalDateTime.now(), pageable);
    }
    
    public Page<Conference> searchConferences(String keyword, Pageable pageable) {
        return conferenceRepository.searchConferences(keyword, pageable);
    }
    
    @Transactional
    public void publishConference(Long id) {
        Conference conference = getConferenceById(id);
        conference.setStatus(Conference.ConferenceStatus.OPEN);
        conferenceRepository.save(conference);
    }
    
    @Transactional
    public void cancelConference(Long id) {
        Conference conference = getConferenceById(id);
        conference.setStatus(Conference.ConferenceStatus.CANCELLED);
        conferenceRepository.save(conference);
    }
    
    public long getTotalConferences() {
        return conferenceRepository.count();
    }
    
    public long getTotalActiveConferences() {
        return conferenceRepository.countByStatus(Conference.ConferenceStatus.OPEN);
    }
}
