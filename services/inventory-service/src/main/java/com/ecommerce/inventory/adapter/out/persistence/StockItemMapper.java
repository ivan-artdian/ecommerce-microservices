package com.ecommerce.inventory.adapter.out.persistence;

import com.ecommerce.inventory.adapter.out.persistence.entity.StockItemEntity;
import com.ecommerce.inventory.domain.model.StockItem;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface StockItemMapper {

    StockItemEntity toEntity(StockItem stockItem);

    default StockItem toDomain(StockItemEntity entity) {
        return new StockItem(
                entity.getProductId(), entity.getAvailableQuantity(),
                entity.getReservedQuantity(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
