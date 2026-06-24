package com.ecommerce.inventory.adapter.out.persistence;

import com.ecommerce.inventory.application.port.out.StockRepository;
import com.ecommerce.inventory.domain.model.StockItem;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class StockPersistenceAdapter implements StockRepository {

    private final JpaStockRepository jpaRepository;
    private final StockItemMapper mapper;

    @Override
    public StockItem save(StockItem item) {
        return mapper.toDomain(jpaRepository.save(mapper.toEntity(item)));
    }

    @Override
    public Optional<StockItem> findByProductId(String productId) {
        return jpaRepository.findById(productId).map(mapper::toDomain);
    }

    @Override
    public List<StockItem> findAllByProductIds(List<String> productIds) {
        return jpaRepository.findAllByProductIdIn(productIds).stream()
                .map(mapper::toDomain).toList();
    }
}
