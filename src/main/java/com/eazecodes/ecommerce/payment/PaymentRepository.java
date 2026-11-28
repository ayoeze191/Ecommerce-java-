package com.eazecodes.ecommerce.payment;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByCustomerIdAndIdempotencyKey(Long customerId, String idempotencyKey);
    Optional<Payment> findByIdAndCustomerId(Long id, Long customerId);
    List<Payment> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
}
