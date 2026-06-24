package com.ecommerce.inventory.application.port.out;

import com.ecommerce.inventory.domain.model.StockItem;

import java.util.List;
import java.util.Optional;

public interface StockRepository {
    StockItem save(StockItem item);
    Optional<StockItem> findByProductId(String productId);
    List<StockItem> findAllByProductIds(List<String> productIds);
}
