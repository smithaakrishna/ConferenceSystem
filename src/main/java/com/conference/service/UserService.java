package com.conference.service;

import com.conference.entity.User;
import com.conference.repository.UserRepository;
import com.conference.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Transactional
    public User registerUser(String name, String email, String password, User.UserRole role) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered!");
        }
        
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setIsActive(true);
        user.setApprovalStatus(role == User.UserRole.ORGANIZER ? 
            User.ApprovalStatus.PENDING : User.ApprovalStatus.APPROVED);
        
        return userRepository.save(user);
    }
    
    public User authenticate(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        
        if (!user.getIsActive()) {
            throw new IllegalStateException("User account is inactive");
        }
        
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }
        
        return user;
    }
    
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
    
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
    
    @Transactional
    public User updateUser(Long id, String name, String phoneNumber, String organization) {
        User user = getUserById(id);
        user.setName(name);
        user.setPhoneNumber(phoneNumber);
        user.setOrganization(organization);
        return userRepository.save(user);
    }
    
    @Transactional
    public void deactivateUser(Long id) {
        User user = getUserById(id);
        user.setIsActive(false);
        userRepository.save(user);
    }
    
    public Page<User> getOrganizersPending(Pageable pageable) {
        return userRepository.findByApprovalStatus(User.ApprovalStatus.PENDING, pageable);
    }
    
    @Transactional
    public void approveOrganizer(Long id) {
        User user = getUserById(id);
        user.setApprovalStatus(User.ApprovalStatus.APPROVED);
        userRepository.save(user);
    }
    
    @Transactional
    public void rejectOrganizer(Long id) {
        User user = getUserById(id);
        user.setApprovalStatus(User.ApprovalStatus.REJECTED);
        userRepository.save(user);
    }
    
    public Page<User> getUsersByRole(User.UserRole role, Pageable pageable) {
        return userRepository.findByRole(role, pageable);
    }
    
    public long getTotalUsers() {
        return userRepository.count();
    }
    
    public long getTotalOrganizers() {
        return userRepository.countByRole(User.UserRole.ORGANIZER);
    }
    
    public long getTotalAttendees() {
        return userRepository.countByRole(User.UserRole.ATTENDEE);
    }
    
    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }
}
