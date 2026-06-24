package com.ecommerce.product.application.service;

import com.ecommerce.product.application.port.in.GetProductQuery;
import com.ecommerce.product.application.port.out.ProductRepository;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
import com.ecommerce.product.domain.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductQueryService implements GetProductQuery {

    private final ProductRepository productRepository;

    @Override
    public Product getById(String productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));
    }

    @Override
    public Page<Product> getAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    @Override
    public List<Product> getByIds(List<String> productIds) {
        return productRepository.findAllByIds(productIds);
    }
}
