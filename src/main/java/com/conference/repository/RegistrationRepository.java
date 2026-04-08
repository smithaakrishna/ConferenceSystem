package com.conference.repository;

import com.conference.entity.Registration;
import com.conference.entity.User;
import com.conference.entity.Conference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    
    Optional<Registration> findByUserAndConference(User user, Conference conference);
    
    Page<Registration> findByUser(User user, Pageable pageable);
    
    Page<Registration> findByConference(Conference conference, Pageable pageable);
    
    Page<Registration> findByConferenceAndStatus(Conference conference, Registration.RegistrationStatus status, Pageable pageable);
    
    List<Registration> findByConferenceAndStatus(Conference conference, Registration.RegistrationStatus status);
    
    long countByConference(Conference conference);
    
    long countByConferenceAndStatus(Conference conference, Registration.RegistrationStatus status);
}
