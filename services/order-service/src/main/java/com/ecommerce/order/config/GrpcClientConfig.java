package com.ecommerce.order.config;

import com.ecommerce.grpc.inventory.InventoryGrpcServiceGrpc;
import com.ecommerce.grpc.product.ProductGrpcServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GrpcClientConfig {

    @Bean
    public InventoryGrpcServiceGrpc.InventoryGrpcServiceBlockingStub inventoryGrpcStub(
            @Value("${grpc.client.inventory-service.host:localhost}") String host,
            @Value("${grpc.client.inventory-service.port:9091}") int port) {
        ManagedChannel channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();
        return InventoryGrpcServiceGrpc.newBlockingStub(channel);
    }

    @Bean
    public ProductGrpcServiceGrpc.ProductGrpcServiceBlockingStub productGrpcStub(
            @Value("${grpc.client.product-service.host:localhost}") String host,
            @Value("${grpc.client.product-service.port:9090}") int port) {
        ManagedChannel channel = ManagedChannelBuilder.forAddress(host, port)
                .usePlaintext()
                .build();
        return ProductGrpcServiceGrpc.newBlockingStub(channel);
    }
}
