package com.ecommerce.inventory.application.port.in;

import java.math.BigDecimal;
import java.util.List;

public interface ReserveStockUseCase {

    record ReservationItem(String productId, int quantity) {}

    record ReservationResult(boolean success, String reservationId, String errorMessage) {}

    ReservationResult reserve(String orderId, String userId, BigDecimal totalAmount,
                              List<ReservationItem> items);
}
