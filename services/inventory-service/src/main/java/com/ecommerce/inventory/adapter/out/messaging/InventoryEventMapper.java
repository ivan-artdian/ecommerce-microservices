package com.ecommerce.inventory.adapter.out.messaging;

import com.ecommerce.events.inventory.StockReleasedEvent;
import com.ecommerce.events.inventory.StockReservedEvent;
import com.ecommerce.inventory.application.port.out.InventoryEventPublisher;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InventoryEventMapper {

    StockReservedEvent.ReservedItem toReservedItem(InventoryEventPublisher.ReservedItem item);

    StockReleasedEvent.ReleasedItem toReleasedItem(InventoryEventPublisher.ReleasedItem item);
}
