package org.example.orderservice.domain.db;

import org.example.orderservice.domain.db.entities.OrderItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemJpaRepository extends JpaRepository<OrderItemEntity,Long> {
}
