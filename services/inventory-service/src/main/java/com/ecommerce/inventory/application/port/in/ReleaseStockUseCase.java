package com.ecommerce.inventory.application.port.in;

import java.util.List;

public interface ReleaseStockUseCase {

    record ReleaseItem(String productId, int quantity) {}

    void release(String orderId, List<ReleaseItem> items);
}
