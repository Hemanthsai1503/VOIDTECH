package com.example.demo.service;

import com.example.demo.entity.Order;
import com.example.demo.entity.Payment;
import com.example.demo.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    @Autowired
    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    // ✅ Create new payment record
    public Payment createPayment(Order order, String method, String status, String transactionId) {
        Payment payment = new Payment(order, status, method, transactionId, order.getTotalAmount(), LocalDateTime.now());
        return paymentRepository.save(payment);
    }

    // ✅ Fetch payment by ID
    public Optional<Payment> getPaymentById(Long id) {
        return paymentRepository.findById(id);
    }

    // ✅ Fetch payment by transactionId
    public Optional<Payment> getPaymentByTransaction(String transactionId) {
        return paymentRepository.findByTransactionId(transactionId);
    }

    // ✅ Mark as refunded
    public void markAsRefunded(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));
        payment.setPaymentStatus("REFUNDED");
        paymentRepository.save(payment);
    }
}