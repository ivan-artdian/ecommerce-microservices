package com.ecommerce.order.application.port.out;

import java.math.BigDecimal;
import java.util.List;

public interface CartGateway {
    record CartItem(String productId, String productName, int quantity, BigDecimal unitPrice) {}
    List<CartItem> getCartItems(String userId);
}
