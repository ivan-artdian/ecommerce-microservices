package com.ecommerce.inventory.application.port.in;

import java.util.List;
import java.util.Map;

public interface UpdateStockUseCase {
    void setStock(String productId, int quantity);
    Map<String, Integer> getStockLevels(List<String> productIds);
}
