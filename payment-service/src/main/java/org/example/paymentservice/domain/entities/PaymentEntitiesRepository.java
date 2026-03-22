package org.example.paymentservice.domain.entities;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PaymentEntitiesRepository extends JpaRepository<PaymentEntities, Long> {
    Optional<PaymentEntities> findByOrderId(Long orderId);
}