package com.ecommerce.order.adapter.out.http;

import com.ecommerce.order.adapter.out.http.dto.CartResponseDto;
import com.ecommerce.order.application.port.out.CartGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class FeignCartGateway implements CartGateway {

    private final CartFeignClient cartFeignClient;

    @Override
    public List<CartItem> getCartItems(String userId) {
        CartResponseDto cart = cartFeignClient.getCart(userId);
        if (cart == null || cart.items() == null) {
            return Collections.emptyList();
        }
        return cart.items().stream()
                .map(item -> new CartItem(
                        item.productId(),
                        item.productName(),
                        item.quantity(),
                        item.unitPrice()))
                .toList();
    }
}
