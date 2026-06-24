package com.ecommerce.cart.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;

@FeignClient(name = "product-service", path = "/api/v1/products")
public interface ProductFeignClient {

    @GetMapping("/{productId}")
    ProductResponse getProduct(@PathVariable("productId") String productId);

    record ProductResponse(String id, String name, BigDecimal price, boolean active) {}
}
