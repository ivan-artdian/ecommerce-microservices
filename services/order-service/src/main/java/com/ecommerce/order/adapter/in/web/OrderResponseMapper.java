package com.ecommerce.order.adapter.in.web;

import com.ecommerce.order.adapter.in.web.dto.OrderResponse;
import com.ecommerce.order.domain.model.Order;
import com.ecommerce.order.domain.model.OrderItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OrderResponseMapper {

    @Mapping(target = "status", expression = "java(order.getStatus().name())")
    OrderResponse toResponse(Order order);

    @Mapping(target = "subtotal", expression = "java(item.subtotal())")
    OrderResponse.OrderItemResponse toItemResponse(OrderItem item);
}
