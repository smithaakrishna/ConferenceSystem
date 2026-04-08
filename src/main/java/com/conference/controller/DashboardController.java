package com.conference.controller;

import com.conference.entity.User;
import com.conference.service.UserService;
import com.conference.service.ConferenceService;
import com.conference.service.PaymentService;
import com.conference.service.RegistrationService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ConferenceService conferenceService;
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private RegistrationService registrationService;
    
    @GetMapping
    public String dashboard(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return "redirect:/auth/login";
        }
        
        User user = userService.getUserById(userId);
        model.addAttribute("user", user);
        
        // Add role-specific data
        switch (user.getRole()) {
            case ATTENDEE:
                return attendeeDashboard(user, model);
            case AUTHOR:
                return authorDashboard(user, model);
            case ORGANIZER:
                return organizerDashboard(user, model);
            case ADMIN:
                return adminDashboard(user, model);
            default:
                return "dashboard/index";
        }
    }
    
    private String attendeeDashboard(User user, Model model) {
        model.addAttribute("totalConferences", conferenceService.getTotalActiveConferences());
        return "dashboard/attendee-dashboard";
    }
    
    private String authorDashboard(User user, Model model) {
        return "dashboard/author-dashboard";
    }
    
    private String organizerDashboard(User user, Model model) {
        long conferenceCount = conferenceService.getConferencesByOrganizer(user, org.springframework.data.domain.PageRequest.of(0, 1)).getTotalElements();
        model.addAttribute("conferenceCount", conferenceCount);
        return "dashboard/organizer-dashboard";
    }
    
    private String adminDashboard(User user, Model model) {
        model.addAttribute("totalUsers", userService.getTotalUsers());
        model.addAttribute("totalOrganizers", userService.getTotalOrganizers());
        model.addAttribute("totalAttendees", userService.getTotalAttendees());
        model.addAttribute("totalConferences", conferenceService.getTotalConferences());
        model.addAttribute("successfulPayments", paymentService.getSuccessfulPaymentCount());
        return "dashboard/admin-dashboard";
    }
}
