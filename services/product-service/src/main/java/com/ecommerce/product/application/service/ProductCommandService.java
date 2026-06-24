package com.ecommerce.product.application.service;

import com.ecommerce.product.application.port.in.CreateProductUseCase;
import com.ecommerce.product.application.port.in.UpdateProductUseCase;
import com.ecommerce.product.application.port.out.ProductEventPublisher;
import com.ecommerce.product.application.port.out.ProductRepository;
import com.ecommerce.product.domain.event.ProductCreatedDomainEvent;
import com.ecommerce.product.domain.event.ProductUpdatedDomainEvent;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
import com.ecommerce.product.domain.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductCommandService implements CreateProductUseCase, UpdateProductUseCase {

    private final ProductRepository productRepository;
    private final ProductEventPublisher eventPublisher;

    @Override
    public Product createProduct(CreateProductUseCase.Command command) {
        Product product = new Product(
                UUID.randomUUID().toString(),
                command.name(),
                command.description(),
                command.price(),
                command.category(),
                command.tags(),
                true,
                Instant.now(),
                Instant.now()
        );

        Product saved = productRepository.save(product);

        eventPublisher.publish(new ProductCreatedDomainEvent(
                saved.getId(), saved.getName(), saved.getDescription(),
                saved.getPrice(), saved.getCategory(), saved.getTags(),
                Instant.now()
        ));

        return saved;
    }

    @Override
    public Product updateProduct(UpdateProductUseCase.Command command) {
        Product product = productRepository.findById(command.productId())
                .orElseThrow(() -> new ProductNotFoundException(command.productId()));

        product.updateDetails(command.name(), command.description(),
                command.price(), command.category(), command.tags());

        Product saved = productRepository.save(product);

        eventPublisher.publish(new ProductUpdatedDomainEvent(
                saved.getId(), saved.getName(), saved.getDescription(),
                saved.getPrice(), saved.getCategory(), saved.getTags(),
                saved.isActive(), Instant.now()
        ));

        return saved;
    }
}
