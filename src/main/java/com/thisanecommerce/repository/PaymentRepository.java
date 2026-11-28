package com.thisanecommerce.repository;

import com.thisanecommerce.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByOrderId(Long orderId);
    Optional<Payment> findByPaymentReference(String paymentReference);
    List<Payment> findByPaymentStatus(String paymentStatus);
}