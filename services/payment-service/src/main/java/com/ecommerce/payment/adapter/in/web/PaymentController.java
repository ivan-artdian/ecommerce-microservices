package com.ecommerce.payment.adapter.in.web;

import com.ecommerce.payment.adapter.in.web.dto.PaymentRequest;
import com.ecommerce.payment.adapter.in.web.dto.PaymentResponse;
import com.ecommerce.payment.application.port.in.ProcessPaymentUseCase;
import com.ecommerce.payment.application.port.out.PaymentRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Payment processing — idempotency key pattern, Saga participant")
public class PaymentController {

    private final ProcessPaymentUseCase processPaymentUseCase;
    private final PaymentRepository paymentRepository;
    private final PaymentResponseMapper mapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Process payment — idempotent via X-Idempotency-Key header")
    public PaymentResponse processPayment(
            @Valid @RequestBody PaymentRequest request,
            @RequestHeader("X-Idempotency-Key") String idempotencyKey,
            @AuthenticationPrincipal String userId) {
        return mapper.toResponse(processPaymentUseCase.processPayment(
                new ProcessPaymentUseCase.Command(idempotencyKey, request.orderId(), userId, request.amount())));
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "Get payment by order ID")
    public PaymentResponse getByOrderId(@PathVariable String orderId) {
        return paymentRepository.findByOrderId(orderId)
                .map(mapper::toResponse)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));
    }
}
