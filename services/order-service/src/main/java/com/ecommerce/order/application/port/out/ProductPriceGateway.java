package com.ecommerce.order.application.port.out;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface ProductPriceGateway {
    record ProductPrice(String productId, String name, BigDecimal price, boolean active) {}
    Map<String, ProductPrice> getPrices(List<String> productIds);
}
