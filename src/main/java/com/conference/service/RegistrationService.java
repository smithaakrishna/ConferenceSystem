package com.conference.service;

import com.conference.entity.Registration;
import com.conference.entity.User;
import com.conference.entity.Conference;
import com.conference.repository.RegistrationRepository;
import com.conference.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class RegistrationService {
    
    @Autowired
    private RegistrationRepository registrationRepository;
    
    @Transactional
    public Registration registerForConference(User user, Conference conference) {
        Optional<Registration> existing = registrationRepository.findByUserAndConference(user, conference);
        
        if (existing.isPresent()) {
            throw new IllegalArgumentException("User is already registered for this conference");
        }
        
        Registration registration = new Registration();
        registration.setUser(user);
        registration.setConference(conference);
        registration.setStatus(Registration.RegistrationStatus.REGISTERED);

        return registrationRepository.save(registration);
    }
    
    public Registration getRegistrationById(Long id) {
        return registrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration not found"));
    }
    
    public Optional<Registration> getRegistrationByUserAndConference(User user, Conference conference) {
        return registrationRepository.findByUserAndConference(user, conference);
    }
    
    public Page<Registration> getRegistrationsByUser(User user, Pageable pageable) {
        return registrationRepository.findByUser(user, pageable);
    }
    
    public Page<Registration> getRegistrationsByConference(Conference conference, Pageable pageable) {
        return registrationRepository.findByConference(conference, pageable);
    }
    
    public Page<Registration> getRegistrationsByConferenceAndStatus(Conference conference, Registration.RegistrationStatus status, Pageable pageable) {
        return registrationRepository.findByConferenceAndStatus(conference, status, pageable);
    }
    
    @Transactional
    public void cancelRegistration(Long id) {
        Registration registration = getRegistrationById(id);
        registration.setStatus(Registration.RegistrationStatus.CANCELLED);
        registrationRepository.save(registration);
    }
    
    @Transactional
    public void markAsCompleted(Long id) {
        Registration registration = getRegistrationById(id);
        registration.setStatus(Registration.RegistrationStatus.COMPLETED);
        registrationRepository.save(registration);
    }
    
    public long getConferenceAttendeeCount(Conference conference) {
        return registrationRepository.countByConferenceAndStatus(conference, Registration.RegistrationStatus.REGISTERED);
    }
    
    public boolean isUserRegistered(User user, Conference conference) {
        return registrationRepository.findByUserAndConference(user, conference).isPresent();
    }
}
