package com.conference.repository;

import com.conference.entity.Conference;
import com.conference.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ConferenceRepository extends JpaRepository<Conference, Long> {
    
    Page<Conference> findByStatus(Conference.ConferenceStatus status, Pageable pageable);
    
    Page<Conference> findByOrganizer(User organizer, Pageable pageable);
    
    List<Conference> findByStatusOrderByConferenceDateAsc(Conference.ConferenceStatus status);
    
    @Query("SELECT c FROM Conference c WHERE c.status = 'OPEN' AND c.registrationDeadline > :now")
    Page<Conference> findActiveConferences(@Param("now") LocalDateTime now, Pageable pageable);
    
    @Query("SELECT c FROM Conference c WHERE " +
           "LOWER(c.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(c.location) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Conference> searchConferences(@Param("keyword") String keyword, Pageable pageable);
    
    long countByOrganizer(User organizer);
    
    long countByStatus(Conference.ConferenceStatus status);
}
