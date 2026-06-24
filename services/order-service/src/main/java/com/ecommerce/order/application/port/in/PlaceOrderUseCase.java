package com.ecommerce.order.application.port.in;

import com.ecommerce.order.domain.model.Order;

public interface PlaceOrderUseCase {

    record Command(
            String userId,
            String userEmail,
            String shippingAddress
    ) {}

    Order placeOrder(Command command);
}
