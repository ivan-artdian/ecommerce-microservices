package com.ecommerce.order.adapter.out.grpc;

import com.ecommerce.grpc.inventory.*;
import com.ecommerce.order.application.port.out.StockCheckGateway;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class GrpcStockCheckGateway implements StockCheckGateway {

    private final InventoryGrpcServiceGrpc.InventoryGrpcServiceBlockingStub inventoryStub;

    @Value("${resilience4j.timelimiter.instances.inventory-grpc.timeout-duration:2s}")
    private String timeoutDuration;

    @Override
    public StockCheckResult checkStock(List<StockItem> items) {
        List<com.ecommerce.grpc.inventory.StockItem> grpcItems = items.stream()
                .map(i -> com.ecommerce.grpc.inventory.StockItem.newBuilder()
                        .setProductId(i.productId())
                        .setQuantity(i.quantity())
                        .build())
                .toList();

        CheckStockResponse response = inventoryStub
                .withDeadlineAfter(parseSeconds(timeoutDuration), TimeUnit.SECONDS)
                .checkStock(CheckStockRequest.newBuilder().addAllItems(grpcItems).build());

        return new StockCheckResult(response.getAvailable());
    }

    private long parseSeconds(String duration) {
        return Long.parseLong(duration.replace("s", ""));
    }
}
