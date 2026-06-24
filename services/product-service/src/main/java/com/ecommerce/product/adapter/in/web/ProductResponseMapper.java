package com.ecommerce.product.adapter.in.web;

import com.ecommerce.product.adapter.in.web.dto.ProductResponse;
import com.ecommerce.product.domain.model.Product;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ProductResponseMapper {

    ProductResponse toResponse(Product product);
}
