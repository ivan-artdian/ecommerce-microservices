package com.ecommerce.search.dto;

import com.ecommerce.search.entity.ProductIndex;

import java.math.BigDecimal;
import java.util.List;

public record SearchResponse(
        String id,
        String name,
        String description,
        BigDecimal price,
        String category,
        List<String> tags
) {
    public static SearchResponse from(ProductIndex p) {
        return new SearchResponse(p.getId(), p.getName(), p.getDescription(),
                p.getPrice(), p.getCategory(), p.getTags());
    }
}
