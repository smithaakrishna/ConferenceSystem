package com.conference.controller;

import com.conference.entity.User;
import com.conference.service.UserService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/auth")
public class AuthController {
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }
    
    @PostMapping("/login")
    public String login(@RequestParam String email, @RequestParam String password, 
                       HttpSession session, Model model) {
        try {
            User user = userService.authenticate(email, password);
            
            // Check if organizer is approved
            if (user.getRole() == User.UserRole.ORGANIZER && 
                user.getApprovalStatus() != User.ApprovalStatus.APPROVED) {
                model.addAttribute("error", "Your organizer account is pending approval");
                return "auth/login";
            }
            
            // Store user in session
            session.setAttribute("userId", user.getId());
            session.setAttribute("userEmail", user.getEmail());
            session.setAttribute("userName", user.getName());
            session.setAttribute("userRole", user.getRole().toString());
            
            return "redirect:/dashboard";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "auth/login";
        }
    }
    
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("roles", User.UserRole.values());
        return "auth/register";
    }
    
    @PostMapping("/register")
    public String register(@RequestParam String name, @RequestParam String email,
                          @RequestParam String password, @RequestParam String role,
                          Model model) {
        try {
            User.UserRole userRole = User.UserRole.valueOf(role);
            userService.registerUser(name, email, password, userRole);
            model.addAttribute("message", "Registration successful! Please login.");
            return "auth/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }
    
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/auth/login";
    }
}
