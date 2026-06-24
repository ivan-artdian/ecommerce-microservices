package com.ecommerce.order.adapter.out.http;

import com.ecommerce.order.adapter.out.http.dto.CartResponseDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "cart-service", path = "/api/v1/cart")
public interface CartFeignClient {

    @GetMapping
    @CircuitBreaker(name = "cart-feign", fallbackMethod = "getCartFallback")
    CartResponseDto getCart(@RequestHeader("X-User-Id") String userId);

    default CartResponseDto getCartFallback(String userId, Exception ex) {
        return CartResponseDto.empty(userId);
    }
}
