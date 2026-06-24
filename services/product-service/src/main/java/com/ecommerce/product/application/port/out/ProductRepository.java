package com.ecommerce.product.application.port.out;

import com.ecommerce.product.domain.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {

    Product save(Product product);

    Optional<Product> findById(String id);

    Page<Product> findAll(Pageable pageable);

    List<Product> findAllByIds(List<String> ids);

    boolean existsById(String id);
}
