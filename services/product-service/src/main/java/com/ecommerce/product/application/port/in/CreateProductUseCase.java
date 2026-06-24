package com.ecommerce.product.application.port.in;

import com.ecommerce.product.domain.model.Product;

import java.math.BigDecimal;
import java.util.List;

public interface CreateProductUseCase {

    record Command(
            String name,
            String description,
            BigDecimal price,
            String category,
            List<String> tags
    ) {}

    Product createProduct(Command command);
}
