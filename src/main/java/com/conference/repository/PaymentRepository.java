package com.conference.repository;

import com.conference.entity.Payment;
import com.conference.entity.User;
import com.conference.entity.Conference;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    Optional<Payment> findByUserAndConferenceAndType(User user, Conference conference, Payment.PaymentType type);
    
    Page<Payment> findByUser(User user, Pageable pageable);
    
    Page<Payment> findByConference(Conference conference, Pageable pageable);
    
    Page<Payment> findByStatus(Payment.PaymentStatus status, Pageable pageable);
    
    Page<Payment> findByType(Payment.PaymentType type, Pageable pageable);
    
    List<Payment> findByStatusAndCreatedAtBetween(Payment.PaymentStatus status, LocalDateTime startDate, LocalDateTime endDate);
    
    long countByStatus(Payment.PaymentStatus status);
    
    long countByType(Payment.PaymentType type);
}
