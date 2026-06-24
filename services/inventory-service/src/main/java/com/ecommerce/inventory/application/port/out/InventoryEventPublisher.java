package com.ecommerce.inventory.application.port.out;

import java.math.BigDecimal;
import java.util.List;

public interface InventoryEventPublisher {
    void publishStockReserved(String orderId, String userId, BigDecimal totalAmount, List<ReservedItem> items);
    void publishStockReservationFailed(String orderId, String productId, String reason);
    void publishStockReleased(String orderId, List<ReleasedItem> items);

    record ReservedItem(String productId, int quantity) {}
    record ReleasedItem(String productId, int quantity) {}
}
