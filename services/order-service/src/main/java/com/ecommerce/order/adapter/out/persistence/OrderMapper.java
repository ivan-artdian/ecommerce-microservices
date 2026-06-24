package com.ecommerce.order.adapter.out.persistence;

import com.ecommerce.order.adapter.out.persistence.entity.OrderEntity;
import com.ecommerce.order.adapter.out.persistence.entity.OrderItemEntity;
import com.ecommerce.order.domain.model.Order;
import com.ecommerce.order.domain.model.OrderItem;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(target = "items", ignore = true)
    OrderEntity toEntity(Order order);

    @AfterMapping
    default void mapItems(Order order, @MappingTarget OrderEntity entity) {
        List<OrderItemEntity> items = order.getItems().stream()
                .map(item -> {
                    OrderItemEntity ie = new OrderItemEntity();
                    ie.setProductId(item.productId());
                    ie.setProductName(item.productName());
                    ie.setQuantity(item.quantity());
                    ie.setUnitPrice(item.unitPrice());
                    ie.setOrder(entity);
                    return ie;
                }).toList();
        entity.setItems(items);
    }

    default Order toDomain(OrderEntity entity) {
        List<OrderItem> items = entity.getItems().stream()
                .map(ie -> new OrderItem(
                        ie.getProductId(), ie.getProductName(),
                        ie.getQuantity(), ie.getUnitPrice()))
                .toList();
        return Order.reconstitute(
                entity.getId(), entity.getUserId(), entity.getUserEmail(),
                entity.getStatus(), entity.getShippingAddress(), items,
                entity.getTotalAmount(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
