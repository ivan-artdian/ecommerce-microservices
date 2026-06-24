package com.ecommerce.product.adapter.out.persistence;

import com.ecommerce.product.adapter.out.persistence.entity.ProductDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

interface SpringDataProductRepository extends MongoRepository<ProductDocument, String> {

    List<ProductDocument> findAllByIdIn(List<String> ids);
}
