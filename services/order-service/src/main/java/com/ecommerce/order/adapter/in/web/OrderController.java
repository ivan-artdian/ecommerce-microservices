package com.ecommerce.order.adapter.in.web;

import com.ecommerce.order.adapter.in.web.dto.OrderResponse;
import com.ecommerce.order.adapter.in.web.dto.PlaceOrderRequest;
import com.ecommerce.order.adapter.in.web.dto.UpdateOrderStatusRequest;
import com.ecommerce.order.application.port.in.PlaceOrderUseCase;
import com.ecommerce.order.application.port.in.UpdateOrderStatusUseCase;
import com.ecommerce.order.application.port.out.OrderRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order management — Saga Choreography + Transactional Outbox")
public class OrderController {

    private final PlaceOrderUseCase placeOrderUseCase;
    private final UpdateOrderStatusUseCase updateOrderStatusUseCase;
    private final OrderRepository orderRepository;
    private final OrderResponseMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Place a new order — triggers Saga flow via Kafka")
    public OrderResponse placeOrder(@Valid @RequestBody PlaceOrderRequest request,
                                    @AuthenticationPrincipal String userId,
                                    @RequestHeader("X-User-Email") String userEmail) {
        return mapper.toResponse(placeOrderUseCase.placeOrder(
                new PlaceOrderUseCase.Command(userId, userEmail, request.shippingAddress())));
    }

    @GetMapping("/{orderId}")
    @Operation(summary = "Get order by ID")
    public OrderResponse getOrder(@PathVariable String orderId,
                                  @AuthenticationPrincipal String userId) {
        return orderRepository.findById(orderId)
                .filter(o -> o.getUserId().equals(userId))
                .map(mapper::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    @GetMapping
    @Operation(summary = "List all orders for authenticated user")
    public Page<OrderResponse> listOrders(@AuthenticationPrincipal String userId,
                                          @PageableDefault(size = 20) Pageable pageable) {
        return orderRepository.findByUserId(userId, pageable).map(mapper::toResponse);
    }

    @GetMapping("/all")
    @Operation(summary = "List all orders — admin only")
    public Page<OrderResponse> listAllOrders(@RequestHeader("X-User-Roles") String roles,
                                              @PageableDefault(size = 50) Pageable pageable) {
        if (!roles.contains("ROLE_ADMIN")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin only");
        }
        return orderRepository.findAll(pageable).map(mapper::toResponse);
    }

    @PatchMapping("/{orderId}/status")
    @Operation(summary = "Update order status — admin only (CONFIRMED→SHIPPED, SHIPPED→DELIVERED)")
    public OrderResponse updateOrderStatus(@PathVariable String orderId,
                                           @RequestHeader("X-User-Roles") String roles,
                                           @Valid @RequestBody UpdateOrderStatusRequest request) {
        if (!roles.contains("ROLE_ADMIN")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin only");
        }
        return mapper.toResponse(updateOrderStatusUseCase.updateStatus(
                new UpdateOrderStatusUseCase.Command(orderId, request.status())));
    }
}
