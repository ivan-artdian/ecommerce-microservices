package com.ecommerce.product.application.port.out;

import com.ecommerce.product.domain.event.ProductDomainEvent;

public interface ProductEventPublisher {

    void publish(ProductDomainEvent event);
}
