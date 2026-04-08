package com.conference.service;

import com.conference.entity.Announcement;
import com.conference.entity.Conference;
import com.conference.entity.User;
import com.conference.repository.AnnouncementRepository;
import com.conference.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AnnouncementService {
    
    @Autowired
    private AnnouncementRepository announcementRepository;
    
    @Transactional
    public Announcement createAnnouncement(Announcement announcement) {
        return announcementRepository.save(announcement);
    }
    
    public Announcement getAnnouncementById(Long id) {
        return announcementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Announcement not found"));
    }
    
    @Transactional
    public Announcement updateAnnouncement(Long id, Announcement updatedAnnouncement) {
        Announcement announcement = getAnnouncementById(id);
        announcement.setTitle(updatedAnnouncement.getTitle());
        announcement.setMessage(updatedAnnouncement.getMessage());
        return announcementRepository.save(announcement);
    }
    
    @Transactional
    public void deleteAnnouncement(Long id) {
        Announcement announcement = getAnnouncementById(id);
        announcementRepository.delete(announcement);
    }
    
    public Page<Announcement> getAnnouncementsByConference(Conference conference, Pageable pageable) {
        return announcementRepository.findByConferenceOrderByCreatedAtDesc(conference, pageable);
    }
    
    public Page<Announcement> getAnnouncementsByOrganizer(User organizer, Pageable pageable) {
        return announcementRepository.findByOrganizer(organizer, pageable);
    }
}
