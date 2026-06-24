package com.ecommerce.product.adapter.out.persistence;

import com.ecommerce.product.adapter.out.persistence.entity.ProductDocument;
import com.ecommerce.product.domain.model.Product;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    ProductDocument toDocument(Product product);

    default Product toDomain(ProductDocument doc) {
        return new Product(
                doc.getId(), doc.getName(), doc.getDescription(),
                doc.getPrice(), doc.getCategory(), doc.getTags(),
                doc.isActive(), doc.getCreatedAt(), doc.getUpdatedAt());
    }
}
