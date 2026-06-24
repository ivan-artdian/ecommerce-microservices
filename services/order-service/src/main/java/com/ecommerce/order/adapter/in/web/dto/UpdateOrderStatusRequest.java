package com.ecommerce.order.adapter.in.web.dto;

import com.ecommerce.order.domain.model.OrderStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(@NotNull OrderStatus status) {}
