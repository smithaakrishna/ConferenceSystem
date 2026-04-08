package com.conference.controller;

import com.conference.entity.Payment;
import com.conference.entity.User;
import com.conference.entity.Conference;
import com.conference.service.PaymentService;
import com.conference.service.UserService;
import com.conference.service.ConferenceService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequestMapping("/payments")
public class PaymentController {
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ConferenceService conferenceService;
    
    @GetMapping("/create")
    public String createPayment(@RequestParam Long conferenceId, HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return "redirect:/auth/login";
        }
        
        User user = userService.getUserById(userId);
        Conference conference = conferenceService.getConferenceById(conferenceId);
        
        model.addAttribute("user", user);
        model.addAttribute("conference", conference);
        
        return "payment/create";
    }
    
    @PostMapping("/process")
    public String processPayment(@RequestParam Long conferenceId, HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return "redirect:/auth/login";
        }
        
        try {
            User user = userService.getUserById(userId);
            Conference conference = conferenceService.getConferenceById(conferenceId);
            
            Payment payment = paymentService.createPayment(user, conference, 
                    conference.getRegistrationFee(), Payment.PaymentType.REGISTRATION);
            
            Payment processedPayment = paymentService.processPayment(payment.getId());
            
            model.addAttribute("payment", processedPayment);
            
            if (processedPayment.getStatus() == Payment.PaymentStatus.SUCCESS) {
                return "redirect:/payments/" + processedPayment.getId() + "/receipt";
            } else {
                model.addAttribute("error", "Payment processing failed. Please try again.");
                return "payment/create";
            }
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "payment/create";
        }
    }
    
    @GetMapping("/{id}/receipt")
    public String viewReceipt(@PathVariable Long id, Model model) {
        Payment payment = paymentService.getPaymentById(id);
        model.addAttribute("payment", payment);
        return "payment/receipt";
    }
    
    @GetMapping("/history")
    public String paymentHistory(@RequestParam(defaultValue = "0") int page,
                                HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return "redirect:/auth/login";
        }
        
        User user = userService.getUserById(userId);
        Page<Payment> payments = paymentService.getPaymentsByUser(user, PageRequest.of(page, 10));
        
        model.addAttribute("payments", payments);
        return "payment/history";
    }
    
    @PostMapping("/{id}/refund")
    public String requestRefund(@PathVariable Long id, @RequestParam String reason, Model model) {
        try {
            Payment payment = paymentService.processRefund(id, reason);
            model.addAttribute("message", "Refund request processed");
            return "redirect:/payments/history";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "payment/history";
        }
    }
}
