package com.ecommerce.product.domain.event;

import java.time.Instant;

public sealed interface ProductDomainEvent permits ProductCreatedDomainEvent, ProductUpdatedDomainEvent {
    String productId();
    Instant occurredAt();
}
