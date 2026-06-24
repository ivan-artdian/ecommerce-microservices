package com.ecommerce.inventory.adapter.in.web;

import com.ecommerce.inventory.application.port.in.UpdateStockUseCase;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final UpdateStockUseCase updateStockUseCase;

    @GetMapping("/stock")
    public Map<String, Integer> getStockLevels(@RequestParam List<String> productIds) {
        return updateStockUseCase.getStockLevels(productIds);
    }

    @PutMapping("/{productId}/stock")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setStock(@PathVariable String productId,
                         @RequestBody @Valid SetStockRequest request) {
        updateStockUseCase.setStock(productId, request.quantity());
    }

    public record SetStockRequest(@Min(0) int quantity) {}
}
