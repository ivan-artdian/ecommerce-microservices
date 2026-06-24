package com.ecommerce.order.application.port.out;

import com.ecommerce.order.domain.model.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface OrderRepository {
    Order save(Order order);
    Optional<Order> findById(String orderId);
    Page<Order> findByUserId(String userId, Pageable pageable);
    Page<Order> findAll(Pageable pageable);
}
