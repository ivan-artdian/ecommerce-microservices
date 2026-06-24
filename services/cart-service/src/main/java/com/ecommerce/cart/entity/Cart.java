package com.ecommerce.cart.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RedisHash("cart")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Cart implements Serializable {

    @Id
    private String userId;

    @Builder.Default
    private Map<String, CartItem> items = new HashMap<>();

    @TimeToLive
    private Long ttlSeconds = 86400L; // 24 hours

    public void addItem(String productId, String productName, int quantity, BigDecimal unitPrice) {
        items.compute(productId, (k, existing) -> {
            if (existing == null) {
                return new CartItem(productId, productName, quantity, unitPrice);
            }
            existing.setQuantity(existing.getQuantity() + quantity);
            return existing;
        });
    }

    public void removeItem(String productId) {
        items.remove(productId);
    }

    public void updateQuantity(String productId, int quantity) {
        CartItem item = items.get(productId);
        if (item == null) throw new com.ecommerce.cart.exception.CartItemNotFoundException("Item not in cart: " + productId);
        if (quantity <= 0) {
            items.remove(productId);
        } else {
            item.setQuantity(quantity);
        }
    }

    public void clear() {
        items.clear();
    }

    public BigDecimal getTotalPrice() {
        return items.values().stream()
                .map(i -> i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
