package com.ecommerce.product.adapter.in.grpc;

import com.ecommerce.grpc.product.*;
import com.ecommerce.product.application.port.in.GetProductQuery;
import com.ecommerce.product.domain.exception.ProductNotFoundException;
import com.ecommerce.product.domain.model.Product;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductGrpcServiceImpl extends ProductGrpcServiceGrpc.ProductGrpcServiceImplBase {

    private final GetProductQuery getProductQuery;

    @Override
    public void getProductPrices(GetProductPricesRequest request,
                                  StreamObserver<GetProductPricesResponse> responseObserver) {
        try {
            List<Product> products = getProductQuery.getByIds(request.getProductIdsList());

            List<ProductPrice> prices = products.stream()
                    .map(p -> ProductPrice.newBuilder()
                            .setProductId(p.getId())
                            .setName(p.getName())
                            .setPriceCents(p.getPriceCents())
                            .setCurrency("IDR")
                            .setActive(p.isActive())
                            .build())
                    .toList();

            responseObserver.onNext(GetProductPricesResponse.newBuilder()
                    .addAllPrices(prices)
                    .build());
            responseObserver.onCompleted();

        } catch (Exception e) {
            log.error("gRPC getProductPrices failed", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }

    @Override
    public void getProduct(GetProductRequest request,
                            StreamObserver<GetProductResponse> responseObserver) {
        try {
            Product product = getProductQuery.getById(request.getProductId());

            responseObserver.onNext(GetProductResponse.newBuilder()
                    .setProductId(product.getId())
                    .setName(product.getName())
                    .setDescription(product.getDescription())
                    .setPriceCents(product.getPriceCents())
                    .setCurrency("IDR")
                    .setCategory(product.getCategory())
                    .setActive(product.isActive())
                    .build());
            responseObserver.onCompleted();

        } catch (ProductNotFoundException e) {
            responseObserver.onError(Status.NOT_FOUND
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        } catch (Exception e) {
            log.error("gRPC getProduct failed", e);
            responseObserver.onError(Status.INTERNAL
                    .withDescription(e.getMessage())
                    .asRuntimeException());
        }
    }
}
