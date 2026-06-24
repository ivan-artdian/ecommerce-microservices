package com.ecommerce.cart.controller;

import com.ecommerce.cart.dto.AddItemRequest;
import com.ecommerce.cart.dto.CartResponse;
import com.ecommerce.cart.dto.UpdateQuantityRequest;
import com.ecommerce.cart.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
@Tag(name = "Cart", description = "Shopping cart — Redis backed, 24h TTL")
public class CartController {

    private final CartService cartService;

    @GetMapping
    @Operation(summary = "Get current user's cart")
    public CartResponse getCart(@RequestHeader("X-User-Id") String userId) {
        return cartService.getCart(userId);
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add item to cart")
    public CartResponse addItem(@RequestHeader("X-User-Id") String userId,
                                 @Valid @RequestBody AddItemRequest request) {
        return cartService.addItem(userId, request);
    }

    @PutMapping("/items/{productId}")
    @Operation(summary = "Update item quantity (0 = remove)")
    public CartResponse updateQuantity(@RequestHeader("X-User-Id") String userId,
                                        @PathVariable String productId,
                                        @Valid @RequestBody UpdateQuantityRequest request) {
        return cartService.updateQuantity(userId, productId, request);
    }

    @DeleteMapping("/items/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Remove item from cart")
    public CartResponse removeItem(@RequestHeader("X-User-Id") String userId,
                                    @PathVariable String productId) {
        return cartService.removeItem(userId, productId);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Clear entire cart")
    public void clearCart(@RequestHeader("X-User-Id") String userId) {
        cartService.clearCart(userId);
    }
}
