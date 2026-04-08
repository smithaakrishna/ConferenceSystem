package com.conference.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.conference.entity.Announcement;
import com.conference.entity.Conference;
import com.conference.entity.Submission;
import com.conference.entity.User;
import com.conference.service.AnnouncementService;
import com.conference.service.ConferenceService;
import com.conference.service.RegistrationService;
import com.conference.service.SubmissionService;
import com.conference.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/organizer")
public class OrganizerController {
    
    @Autowired
    private ConferenceService conferenceService;
    
    @Autowired
    private SubmissionService submissionService;
    
    @Autowired
    private RegistrationService registrationService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private AnnouncementService announcementService;
    
    @GetMapping("/conferences")
    public String myConferences(@RequestParam(defaultValue = "0") int page,
                               HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return "redirect:/auth/login";
        }
        
        User organizer = userService.getUserById(userId);
        Page<Conference> conferences = conferenceService.getConferencesByOrganizer(organizer, PageRequest.of(page, 10));
        
        model.addAttribute("conferences", conferences);
        return "organizer/conferences";
    }
    
    @GetMapping("/conferences/create")
    public String createConferencePage() {
        return "organizer/create-conference";
    }
    
    @PostMapping("/conferences/create")
    public String createConference(@RequestParam String title,
                                  @RequestParam String description,
                                  @RequestParam String conferenceDate,
                                  @RequestParam String location,
                                  @RequestParam BigDecimal registrationFee,
                                  @RequestParam(required = false) BigDecimal submissionFee,
                                  @RequestParam String submissionDeadline,
                                  @RequestParam String registrationDeadline,
                                  @RequestParam(required = false) Integer maxAttendees,
                                  @RequestParam(required = false) String tracks,
                                  HttpSession session, Model model) {
        try {
            User organizer = userService.getUserById((Long) session.getAttribute("userId"));
            
            Conference conference = new Conference();
            conference.setTitle(title);
            conference.setDescription(description);
            conference.setConferenceDate(LocalDateTime.parse(conferenceDate, DateTimeFormatter.ISO_DATE_TIME));
            conference.setLocation(location);
            conference.setRegistrationFee(registrationFee);
            conference.setSubmissionFee(submissionFee != null ? submissionFee : BigDecimal.ZERO);
            conference.setSubmissionDeadline(LocalDateTime.parse(submissionDeadline, DateTimeFormatter.ISO_DATE_TIME));
            conference.setRegistrationDeadline(LocalDateTime.parse(registrationDeadline, DateTimeFormatter.ISO_DATE_TIME));
            conference.setMaxAttendees(maxAttendees);
            conference.setTracks(tracks);
            conference.setOrganizer(organizer);
            conference.setStatus(Conference.ConferenceStatus.DRAFT);
            
            conferenceService.createConference(conference);
            model.addAttribute("message", "Conference created successfully");
            return "redirect:/organizer/conferences";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "organizer/create-conference";
        }
    }
    
    @GetMapping("/conferences/{id}/edit")
    public String editConferencePage(@PathVariable Long id, Model model) {
        Conference conference = conferenceService.getConferenceById(id);
        model.addAttribute("conference", conference);
        return "organizer/edit-conference";
    }
    
    @PostMapping("/conferences/{id}/edit")
    public String updateConference(@PathVariable Long id,
                                  @RequestParam String title,
                                  @RequestParam String description,
                                  @RequestParam String conferenceDate,
                                  @RequestParam String location,
                                  @RequestParam BigDecimal registrationFee,
                                  @RequestParam(required = false) BigDecimal submissionFee,
                                  @RequestParam String submissionDeadline,
                                  @RequestParam String registrationDeadline,
                                  @RequestParam(required = false) Integer maxAttendees,
                                  @RequestParam(required = false) String tracks,
                                  Model model) {
        try {
            Conference conference = conferenceService.getConferenceById(id);
            
            conference.setTitle(title);
            conference.setDescription(description);
            conference.setConferenceDate(LocalDateTime.parse(conferenceDate, DateTimeFormatter.ISO_DATE_TIME));
            conference.setLocation(location);
            conference.setRegistrationFee(registrationFee);
            conference.setSubmissionFee(submissionFee != null ? submissionFee : BigDecimal.ZERO);
            conference.setSubmissionDeadline(LocalDateTime.parse(submissionDeadline, DateTimeFormatter.ISO_DATE_TIME));
            conference.setRegistrationDeadline(LocalDateTime.parse(registrationDeadline, DateTimeFormatter.ISO_DATE_TIME));
            conference.setMaxAttendees(maxAttendees);
            conference.setTracks(tracks);
            
            conferenceService.updateConference(id, conference);
            
            return "redirect:/organizer/conferences/" + id + "/view";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "organizer/edit-conference";
        }
    }
    
    @PostMapping("/conferences/{id}/publish")
    public String publishConference(@PathVariable Long id) {
        conferenceService.publishConference(id);
        return "redirect:/organizer/conferences";
    }
    
    @PostMapping("/conferences/{id}/cancel")
    public String cancelConference(@PathVariable Long id) {
        conferenceService.cancelConference(id);
        return "redirect:/organizer/conferences";
    }
    
    @GetMapping("/conferences/{id}/submissions")
    public String conferenceSubmissions(@PathVariable Long id,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(required = false) String status,
                                       Model model) {
        Conference conference = conferenceService.getConferenceById(id);
        
        Page<Submission> submissions;
        if (status != null && !status.isEmpty()) {
            submissions = submissionService.getSubmissionsByConferenceAndStatus(conference, 
                    Submission.SubmissionStatus.valueOf(status), PageRequest.of(page, 10));
        } else {
            submissions = submissionService.getSubmissionsByConference(conference, PageRequest.of(page, 10));
        }
        
        model.addAttribute("conference", conference);
        model.addAttribute("submissions", submissions);
        model.addAttribute("selectedStatus", status);
        return "organizer/submissions";
    }
    
    @PostMapping("/submissions/{id}/approve")
    public String approveSubmission(@PathVariable Long id,
                                   @RequestParam(required = false) String comments,
                                   Model model) {
        try {
            submissionService.approveSubmission(id, comments != null ? comments : "");
            return "redirect:/organizer/submissions";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "organizer/submissions";
        }
    }
    
    @PostMapping("/submissions/{id}/reject")
    public String rejectSubmission(@PathVariable Long id,
                                  @RequestParam(required = false) String comments,
                                  Model model) {
        try {
            submissionService.rejectSubmission(id, comments != null ? comments : "");
            return "redirect:/organizer/submissions";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "organizer/submissions";
        }
    }
    
    @GetMapping("/conferences/{id}/attendees")
    public String conferenceAttendees(@PathVariable Long id,
                                     @RequestParam(defaultValue = "0") int page,
                                     Model model) {
        Conference conference = conferenceService.getConferenceById(id);
        var registrations = registrationService.getRegistrationsByConference(conference, PageRequest.of(page, 10));
        
        model.addAttribute("conference", conference);
        model.addAttribute("registrations", registrations);
        return "organizer/attendees";
    }
    
    @PostMapping("/conferences/{id}/announcement")
    public String createAnnouncement(@PathVariable Long id,
                                    @RequestParam String title,
                                    @RequestParam String message,
                                    HttpSession session, Model model) {
        try {
            User organizer = userService.getUserById((Long) session.getAttribute("userId"));
            Conference conference = conferenceService.getConferenceById(id);
            
            Announcement announcement = new Announcement();
            announcement.setTitle(title);
            announcement.setMessage(message);
            announcement.setOrganizer(organizer);
            announcement.setConference(conference);
            
            announcementService.createAnnouncement(announcement);
            return "redirect:/organizer/conferences/" + id + "/view";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "organizer/conferences";
        }
    }
}
