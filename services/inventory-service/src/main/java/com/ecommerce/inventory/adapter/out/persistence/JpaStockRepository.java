package com.ecommerce.inventory.adapter.out.persistence;

import com.ecommerce.inventory.adapter.out.persistence.entity.StockItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface JpaStockRepository extends JpaRepository<StockItemEntity, String> {
    List<StockItemEntity> findAllByProductIdIn(List<String> productIds);
}
