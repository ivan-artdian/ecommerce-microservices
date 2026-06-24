package com.ecommerce.inventory.application.service;

import com.ecommerce.inventory.application.port.in.CheckStockUseCase;
import com.ecommerce.inventory.application.port.in.ReleaseStockUseCase;
import com.ecommerce.inventory.application.port.in.ReserveStockUseCase;
import com.ecommerce.inventory.application.port.in.UpdateStockUseCase;
import com.ecommerce.inventory.application.port.out.InventoryEventPublisher;
import com.ecommerce.inventory.application.port.out.StockRepository;
import com.ecommerce.inventory.domain.model.StockItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService implements CheckStockUseCase, ReserveStockUseCase, ReleaseStockUseCase, UpdateStockUseCase {

    private final StockRepository stockRepository;
    private final InventoryEventPublisher eventPublisher;

    @Override
    @Transactional(readOnly = true)
    public StockCheckResult checkStock(List<StockCheckItem> items) {
        List<String> productIds = items.stream().map(StockCheckItem::productId).toList();
        Map<String, StockItem> stockMap = stockRepository.findAllByProductIds(productIds)
                .stream().collect(Collectors.toMap(StockItem::getProductId, s -> s));

        List<StockCheckResult.ItemAvailability> availability = items.stream()
                .map(item -> {
                    StockItem stock = stockMap.get(item.productId());
                    int available = stock != null ? stock.getAvailableQuantity() : 0;
                    return new StockCheckResult.ItemAvailability(
                            item.productId(), item.quantity(), available,
                            available >= item.quantity());
                })
                .toList();

        boolean allAvailable = availability.stream().allMatch(StockCheckResult.ItemAvailability::sufficient);
        return new StockCheckResult(allAvailable, availability);
    }

    @Override
    @Transactional
    public ReservationResult reserve(String orderId, String userId, BigDecimal totalAmount,
                                      List<ReservationItem> items) {
        List<String> productIds = items.stream().map(ReservationItem::productId).toList();
        Map<String, StockItem> stockMap = stockRepository.findAllByProductIds(productIds)
                .stream().collect(Collectors.toMap(StockItem::getProductId, s -> s));

        for (ReservationItem item : items) {
            StockItem stock = stockMap.get(item.productId());
            if (stock == null || !stock.canReserve(item.quantity())) {
                String reason = stock == null ? "Product not found in inventory"
                        : "Insufficient stock: available=%d, requested=%d"
                            .formatted(stock.getAvailableQuantity(), item.quantity());
                log.warn("Stock reservation failed orderId={} productId={} reason={}",
                        orderId, item.productId(), reason);
                eventPublisher.publishStockReservationFailed(orderId, item.productId(), reason);
                return new ReservationResult(false, null, reason);
            }
        }

        for (ReservationItem item : items) {
            StockItem stock = stockMap.get(item.productId());
            stock.reserve(item.quantity());
            stockRepository.save(stock);
        }

        String reservationId = UUID.randomUUID().toString();
        List<InventoryEventPublisher.ReservedItem> reservedItems = items.stream()
                .map(i -> new InventoryEventPublisher.ReservedItem(i.productId(), i.quantity()))
                .toList();
        eventPublisher.publishStockReserved(orderId, userId, totalAmount, reservedItems);

        log.info("Stock reserved orderId={} reservationId={}", orderId, reservationId);
        return new ReservationResult(true, reservationId, null);
    }

    @Override
    @Transactional
    public void release(String orderId, List<ReleaseItem> items) {
        List<String> productIds = items.stream().map(ReleaseItem::productId).toList();
        Map<String, StockItem> stockMap = stockRepository.findAllByProductIds(productIds)
                .stream().collect(Collectors.toMap(StockItem::getProductId, s -> s));

        for (ReleaseItem item : items) {
            StockItem stock = stockMap.get(item.productId());
            if (stock != null) {
                stock.release(item.quantity());
                stockRepository.save(stock);
            }
        }

        List<InventoryEventPublisher.ReleasedItem> releasedItems = items.stream()
                .map(i -> new InventoryEventPublisher.ReleasedItem(i.productId(), i.quantity()))
                .toList();
        eventPublisher.publishStockReleased(orderId, releasedItems);
        log.info("Stock released orderId={}", orderId);
    }

    @Override
    @Transactional
    public void setStock(String productId, int quantity) {
        StockItem item = stockRepository.findByProductId(productId)
                .orElse(StockItem.create(productId));
        item.setStock(quantity);
        stockRepository.save(item);
        log.info("Stock set productId={} quantity={}", productId, quantity);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Integer> getStockLevels(List<String> productIds) {
        return stockRepository.findAllByProductIds(productIds).stream()
                .collect(Collectors.toMap(StockItem::getProductId, StockItem::getAvailableQuantity));
    }
}
