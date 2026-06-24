package com.ecommerce.cart.service;

import com.ecommerce.cart.client.ProductFeignClient;
import com.ecommerce.cart.dto.AddItemRequest;
import com.ecommerce.cart.dto.CartResponse;
import com.ecommerce.cart.dto.UpdateQuantityRequest;
import com.ecommerce.cart.entity.Cart;
import com.ecommerce.cart.exception.CartNotFoundException;
import com.ecommerce.cart.exception.ProductNotAvailableException;
import com.ecommerce.cart.repository.CartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final ProductFeignClient productFeignClient;

    public CartResponse getCart(String userId) {
        Cart cart = cartRepository.findById(userId)
                .orElseGet(() -> Cart.builder().userId(userId).build());
        return CartResponse.from(cart);
    }

    public CartResponse addItem(String userId, AddItemRequest request) {
        ProductFeignClient.ProductResponse product = productFeignClient.getProduct(request.productId());
        if (!product.active()) {
            throw new ProductNotAvailableException("Product is not available: " + request.productId());
        }
        Cart cart = cartRepository.findById(userId)
                .orElseGet(() -> Cart.builder().userId(userId).build());
        cart.addItem(request.productId(), product.name(), request.quantity(), product.price());
        return CartResponse.from(cartRepository.save(cart));
    }

    public CartResponse updateQuantity(String userId, String productId, UpdateQuantityRequest request) {
        Cart cart = cartRepository.findById(userId)
                .orElseThrow(() -> new CartNotFoundException("Cart not found for user: " + userId));
        cart.updateQuantity(productId, request.quantity());
        return CartResponse.from(cartRepository.save(cart));
    }

    public CartResponse removeItem(String userId, String productId) {
        Cart cart = cartRepository.findById(userId)
                .orElseThrow(() -> new CartNotFoundException("Cart not found for user: " + userId));
        cart.removeItem(productId);
        return CartResponse.from(cartRepository.save(cart));
    }

    public void clearCart(String userId) {
        Cart cart = cartRepository.findById(userId)
                .orElseGet(() -> Cart.builder().userId(userId).build());
        cart.clear();
        cartRepository.save(cart);
    }
}
