package com.conference.repository;

import com.conference.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    Page<User> findByRole(User.UserRole role, Pageable pageable);
    
    Page<User> findByApprovalStatus(User.ApprovalStatus status, Pageable pageable);
    
    long countByRole(User.UserRole role);
    
    long countByApprovalStatus(User.ApprovalStatus status);
    
    boolean existsByEmail(String email);
}
