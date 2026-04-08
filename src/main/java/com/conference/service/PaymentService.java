package com.conference.service;

import com.conference.entity.Payment;
import com.conference.entity.User;
import com.conference.entity.Conference;
import com.conference.repository.PaymentRepository;
import com.conference.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Transactional
    public Payment createPayment(User user, Conference conference, BigDecimal amount, Payment.PaymentType type) {
        Payment payment = new Payment();
        payment.setUser(user);
        payment.setConference(conference);
        payment.setAmount(amount);
        payment.setType(type);
        payment.setStatus(Payment.PaymentStatus.PENDING);
        payment.setMethod("CARD");

        return paymentRepository.save(payment);
    }
    
    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
    }
    
    @Transactional
    public Payment processPayment(Long paymentId) {
        Payment payment = getPaymentById(paymentId);
        
        // Mock payment gateway - randomly succeed or fail
        boolean success = mockPaymentGateway();
        
        if (success) {
            payment.setStatus(Payment.PaymentStatus.SUCCESS);
            payment.setTransactionId("TXN-" + UUID.randomUUID().toString());
            payment.setReceiptContent(generateReceipt(payment));
        } else {
            payment.setStatus(Payment.PaymentStatus.FAILED);
        }
        
        return paymentRepository.save(payment);
    }
    
    @Transactional
    public Payment processRefund(Long paymentId, String reason) {
        Payment payment = getPaymentById(paymentId);
        
        if (payment.getStatus() != Payment.PaymentStatus.SUCCESS) {
            throw new IllegalStateException("Only successful payments can be refunded");
        }
        
        payment.setRefundFlag(true);
        payment.setRefundReason(reason);
        payment.setRefundDate(LocalDateTime.now());
        
        return paymentRepository.save(payment);
    }
    
    public Optional<Payment> getPaymentByUserConferenceAndType(User user, Conference conference, Payment.PaymentType type) {
        return paymentRepository.findByUserAndConferenceAndType(user, conference, type);
    }
    
    public Page<Payment> getPaymentsByUser(User user, Pageable pageable) {
        return paymentRepository.findByUser(user, pageable);
    }
    
    public Page<Payment> getPaymentsByConference(Conference conference, Pageable pageable) {
        return paymentRepository.findByConference(conference, pageable);
    }
    
    public Page<Payment> getPaymentsByStatus(Payment.PaymentStatus status, Pageable pageable) {
        return paymentRepository.findByStatus(status, pageable);
    }
    
    public Page<Payment> getPaymentsByType(Payment.PaymentType type, Pageable pageable) {
        return paymentRepository.findByType(type, pageable);
    }
    
    public long getSuccessfulPaymentCount() {
        return paymentRepository.countByStatus(Payment.PaymentStatus.SUCCESS);
    }
    
    public long getPendingPaymentCount() {
        return paymentRepository.countByStatus(Payment.PaymentStatus.PENDING);
    }
    
    public Page<Payment> getAllPayments(Pageable pageable) {
        return paymentRepository.findAll(pageable);
    }
    
    private boolean mockPaymentGateway() {
        // 80% success rate for demo purposes
        return Math.random() < 0.8;
    }
    
    private String generateReceipt(Payment payment) {
        return "RECEIPT\n" +
                "========================\n" +
                "Transaction ID: " + payment.getTransactionId() + "\n" +
                "Date: " + payment.getCreatedAt() + "\n" +
                "Amount: $" + payment.getAmount() + "\n" +
                "Type: " + payment.getType() + "\n" +
                "Status: " + payment.getStatus() + "\n" +
                "========================\n" +
                "Thank you for your payment.";
    }
}
