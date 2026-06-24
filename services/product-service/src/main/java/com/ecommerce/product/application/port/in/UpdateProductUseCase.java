package com.ecommerce.product.application.port.in;

import com.ecommerce.product.domain.model.Product;

import java.math.BigDecimal;
import java.util.List;

public interface UpdateProductUseCase {

    record Command(
            String productId,
            String name,
            String description,
            BigDecimal price,
            String category,
            List<String> tags
    ) {}

    Product updateProduct(Command command);
}
