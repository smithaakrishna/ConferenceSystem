package com.conference.controller;

import com.conference.entity.Conference;
import com.conference.entity.User;
import com.conference.service.ConferenceService;
import com.conference.service.RegistrationService;
import com.conference.service.UserService;
import com.conference.service.AnnouncementService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/conferences")
public class ConferenceController {
    
    @Autowired
    private ConferenceService conferenceService;
    
    @Autowired
    private RegistrationService registrationService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private AnnouncementService announcementService;
    
    @GetMapping
    public String listConferences(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(required = false) String keyword,
                                 Model model) {
        Page<Conference> conferences;
        if (keyword != null && !keyword.isEmpty()) {
            conferences = conferenceService.searchConferences(keyword, PageRequest.of(page, 10));
        } else {
            conferences = conferenceService.getConferencesByStatus(Conference.ConferenceStatus.OPEN, PageRequest.of(page, 10));
        }
        
        model.addAttribute("conferences", conferences);
        model.addAttribute("keyword", keyword);
        return "conference/list";
    }
    
    @GetMapping("/{id}")
    public String conferenceDetail(@PathVariable Long id, Model model, HttpSession session) {
        Conference conference = conferenceService.getConferenceById(id);
        model.addAttribute("conference", conference);
        
        Long userId = (Long) session.getAttribute("userId");
        if (userId != null) {
            User user = userService.getUserById(userId);
            boolean isRegistered = registrationService.isUserRegistered(user, conference);
            model.addAttribute("isRegistered", isRegistered);
        }
        
        var announcements = announcementService.getAnnouncementsByConference(conference, PageRequest.of(0, 5));
        model.addAttribute("announcements", announcements.getContent());
        
        return "conference/detail";
    }
    
    @PostMapping("/{id}/register")
    public String registerForConference(@PathVariable Long id, HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return "redirect:/auth/login";
        }
        
        try {
            User user = userService.getUserById(userId);
            Conference conference = conferenceService.getConferenceById(id);
            
            registrationService.registerForConference(user, conference);
            model.addAttribute("message", "Registration successful! Proceed to payment.");
            return "redirect:/payments/create?conferenceId=" + id;
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "redirect:/conferences/" + id;
        }
    }
}
