package com.ecommerce.product.adapter.out.persistence.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Document(collection = "products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDocument {

    @Id
    private String id;

    private String name;
    private String description;
    private BigDecimal price;
    private String category;
    private List<String> tags;
    private boolean active;
    private Instant createdAt;
    private Instant updatedAt;
}
