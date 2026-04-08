package com.conference.repository;

import com.conference.entity.Announcement;
import com.conference.entity.Conference;
import com.conference.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    
    Page<Announcement> findByConference(Conference conference, Pageable pageable);
    
    Page<Announcement> findByOrganizer(User organizer, Pageable pageable);
    
    Page<Announcement> findByConferenceOrderByCreatedAtDesc(Conference conference, Pageable pageable);
}
