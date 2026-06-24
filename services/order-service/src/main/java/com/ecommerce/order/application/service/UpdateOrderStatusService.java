package com.ecommerce.order.application.service;

import com.ecommerce.order.application.port.in.UpdateOrderStatusUseCase;
import com.ecommerce.order.application.port.out.NotificationPort;
import com.ecommerce.order.application.port.out.OrderRepository;
import com.ecommerce.order.domain.model.Order;
import com.ecommerce.order.domain.model.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UpdateOrderStatusService implements UpdateOrderStatusUseCase {

    private final OrderRepository orderRepository;
    private final NotificationPort notificationPort;

    @Override
    @Transactional
    public Order updateStatus(Command command) {
        Order order = orderRepository.findById(command.orderId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        if (command.targetStatus() == OrderStatus.SHIPPED) {
            order.ship();
            Order saved = orderRepository.save(order);
            notificationPort.sendShipmentDispatched(saved.getUserEmail(), saved.getId());
            return saved;
        } else if (command.targetStatus() == OrderStatus.DELIVERED) {
            order.deliver();
            Order saved = orderRepository.save(order);
            notificationPort.sendOrderDelivered(saved.getUserEmail(), saved.getId());
            return saved;
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Only SHIPPED and DELIVERED transitions are allowed via this endpoint");
        }
    }
}
