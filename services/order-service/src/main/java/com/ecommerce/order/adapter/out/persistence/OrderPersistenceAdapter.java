package com.ecommerce.order.adapter.out.persistence;

import com.ecommerce.order.application.port.out.OrderRepository;
import com.ecommerce.order.domain.model.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
class OrderPersistenceAdapter implements OrderRepository {

    private final JpaOrderRepository jpaOrderRepository;
    private final OrderMapper mapper;

    @Override
    public Order save(Order order) {
        return mapper.toDomain(jpaOrderRepository.save(mapper.toEntity(order)));
    }

    @Override
    public Optional<Order> findById(String orderId) {
        return jpaOrderRepository.findById(orderId).map(mapper::toDomain);
    }

    @Override
    public Page<Order> findByUserId(String userId, Pageable pageable) {
        return jpaOrderRepository.findByUserId(userId, pageable).map(mapper::toDomain);
    }

    @Override
    public Page<Order> findAll(Pageable pageable) {
        return jpaOrderRepository.findAll(pageable).map(mapper::toDomain);
    }
}
