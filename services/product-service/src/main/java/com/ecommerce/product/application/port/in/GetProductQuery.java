package com.ecommerce.product.application.port.in;

import com.ecommerce.product.domain.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface GetProductQuery {

    Product getById(String productId);

    Page<Product> getAll(Pageable pageable);

    List<Product> getByIds(List<String> productIds);
}
