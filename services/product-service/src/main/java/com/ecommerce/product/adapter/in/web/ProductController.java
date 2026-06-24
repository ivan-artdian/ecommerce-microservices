package com.ecommerce.product.adapter.in.web;

import com.ecommerce.product.adapter.in.web.dto.CreateProductRequest;
import com.ecommerce.product.adapter.in.web.dto.ProductResponse;
import com.ecommerce.product.adapter.in.web.dto.UpdateProductRequest;
import com.ecommerce.product.application.port.in.CreateProductUseCase;
import com.ecommerce.product.application.port.in.GetProductQuery;
import com.ecommerce.product.application.port.in.UpdateProductUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Product catalog management")
public class ProductController {

    private final CreateProductUseCase createProductUseCase;
    private final UpdateProductUseCase updateProductUseCase;
    private final GetProductQuery getProductQuery;
    private final ProductResponseMapper mapper;

    @GetMapping
    @Operation(summary = "List all active products")
    public Page<ProductResponse> listProducts(@PageableDefault(size = 20) Pageable pageable) {
        return getProductQuery.getAll(pageable).map(mapper::toResponse);
    }

    @GetMapping("/{productId}")
    @Operation(summary = "Get product by ID")
    public ProductResponse getProduct(@PathVariable String productId) {
        return mapper.toResponse(getProductQuery.getById(productId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Create product (admin)", security = @SecurityRequirement(name = "bearerAuth"))
    public ProductResponse createProduct(@Valid @RequestBody CreateProductRequest request) {
        return mapper.toResponse(createProductUseCase.createProduct(new CreateProductUseCase.Command(
                request.name(), request.description(), request.price(),
                request.category(), request.tags())));
    }

    @PutMapping("/{productId}")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    @Operation(summary = "Update product (admin)", security = @SecurityRequirement(name = "bearerAuth"))
    public ProductResponse updateProduct(@PathVariable String productId,
                                          @Valid @RequestBody UpdateProductRequest request) {
        return mapper.toResponse(updateProductUseCase.updateProduct(new UpdateProductUseCase.Command(
                productId, request.name(), request.description(),
                request.price(), request.category(), request.tags())));
    }
}
