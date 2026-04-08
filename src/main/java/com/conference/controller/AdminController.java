package com.conference.controller;

import com.conference.entity.User;
import com.conference.entity.Payment;
import com.conference.service.UserService;
import com.conference.service.PaymentService;
import com.conference.service.ConferenceService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private ConferenceService conferenceService;
    
    @GetMapping
    public String adminDashboard(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return "redirect:/auth/login";
        }
        
        model.addAttribute("totalUsers", userService.getTotalUsers());
        model.addAttribute("totalOrganizers", userService.getTotalOrganizers());
        model.addAttribute("totalAttendees", userService.getTotalAttendees());
        model.addAttribute("totalConferences", conferenceService.getTotalConferences());
        model.addAttribute("successfulPayments", paymentService.getSuccessfulPaymentCount());
        model.addAttribute("pendingPayments", paymentService.getPendingPaymentCount());
        
        return "admin/dashboard";
    }
    
    @GetMapping("/users")
    public String manageUsers(@RequestParam(defaultValue = "0") int page,
                             @RequestParam(required = false) String role,
                             Model model) {
        Page<User> users;
        
        if (role != null && !role.isEmpty()) {
            users = userService.getUsersByRole(User.UserRole.valueOf(role), PageRequest.of(page, 10));
        } else {
            users = userService.getAllUsers(PageRequest.of(page, 10));
        }
        
        model.addAttribute("users", users);
        model.addAttribute("selectedRole", role);
        return "admin/users";
    }
    
    @GetMapping("/organizers/pending")
    public String pendingOrganizers(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<User> organizers = userService.getOrganizersPending(PageRequest.of(page, 10));
        model.addAttribute("organizers", organizers);
        return "admin/pending-organizers";
    }
    
    @PostMapping("/organizers/{id}/approve")
    public String approveOrganizer(@PathVariable Long id) {
        userService.approveOrganizer(id);
        return "redirect:/admin/organizers/pending";
    }
    
    @PostMapping("/organizers/{id}/reject")
    public String rejectOrganizer(@PathVariable Long id) {
        userService.rejectOrganizer(id);
        return "redirect:/admin/organizers/pending";
    }
    
    @PostMapping("/users/{id}/deactivate")
    public String deactivateUser(@PathVariable Long id) {
        userService.deactivateUser(id);
        return "redirect:/admin/users";
    }
    
    @GetMapping("/payments")
    public String managePayments(@RequestParam(defaultValue = "0") int page,
                                @RequestParam(required = false) String status,
                                Model model) {
        Page<Payment> payments;
        
        if (status != null && !status.isEmpty()) {
            payments = paymentService.getPaymentsByStatus(Payment.PaymentStatus.valueOf(status), PageRequest.of(page, 10));
        } else {
            payments = paymentService.getAllPayments(PageRequest.of(page, 10));
        }
        
        model.addAttribute("payments", payments);
        model.addAttribute("selectedStatus", status);
        return "admin/payments";
    }
    
    @PostMapping("/payments/{id}/refund")
    public String processRefund(@PathVariable Long id, @RequestParam String reason, Model model) {
        try {
            paymentService.processRefund(id, reason);
            return "redirect:/admin/payments";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "admin/payments";
        }
    }
    
    @GetMapping("/analytics")
    public String viewAnalytics(Model model) {
        model.addAttribute("totalUsers", userService.getTotalUsers());
        model.addAttribute("totalOrganizers", userService.getTotalOrganizers());
        model.addAttribute("totalAttendees", userService.getTotalAttendees());
        model.addAttribute("totalConferences", conferenceService.getTotalConferences());
        model.addAttribute("activeConferences", conferenceService.getTotalActiveConferences());
        model.addAttribute("successfulPayments", paymentService.getSuccessfulPaymentCount());
        
        return "admin/analytics";
    }
}
