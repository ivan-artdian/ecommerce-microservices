package com.ecommerce.order.adapter.out.grpc;

import com.ecommerce.grpc.product.*;
import com.ecommerce.order.application.port.out.ProductPriceGateway;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GrpcProductPriceGateway implements ProductPriceGateway {

    private final ProductGrpcServiceGrpc.ProductGrpcServiceBlockingStub productStub;

    @Value("${resilience4j.timelimiter.instances.product-grpc.timeout-duration:2s}")
    private String timeoutDuration;

    @Override
    public Map<String, ProductPrice> getPrices(List<String> productIds) {
        GetProductPricesResponse response = productStub
                .withDeadlineAfter(parseSeconds(timeoutDuration), TimeUnit.SECONDS)
                .getProductPrices(GetProductPricesRequest.newBuilder().addAllProductIds(productIds).build());

        return response.getPricesList().stream()
                .collect(Collectors.toMap(
                        com.ecommerce.grpc.product.ProductPrice::getProductId,
                        p -> new ProductPrice(
                                p.getProductId(), p.getName(),
                                BigDecimal.valueOf(p.getPriceCents(), 2),
                                p.getActive())
                ));
    }

    private long parseSeconds(String duration) {
        return Long.parseLong(duration.replace("s", ""));
    }
}
