package com.ecommerce.order.adapter.out.persistence;

import com.ecommerce.order.adapter.out.persistence.entity.OrderEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

interface JpaOrderRepository extends JpaRepository<OrderEntity, String> {
    Page<OrderEntity> findByUserId(String userId, Pageable pageable);
}
