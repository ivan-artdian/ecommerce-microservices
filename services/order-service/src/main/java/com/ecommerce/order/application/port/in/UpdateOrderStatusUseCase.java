package com.ecommerce.order.application.port.in;

import com.ecommerce.order.domain.model.Order;
import com.ecommerce.order.domain.model.OrderStatus;

public interface UpdateOrderStatusUseCase {
    Order updateStatus(Command command);
    record Command(String orderId, OrderStatus targetStatus) {}
}
