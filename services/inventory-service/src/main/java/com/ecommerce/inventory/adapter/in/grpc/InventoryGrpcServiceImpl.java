package com.ecommerce.inventory.adapter.in.grpc;

import com.ecommerce.grpc.inventory.*;
import com.ecommerce.inventory.application.port.in.CheckStockUseCase;
import com.ecommerce.inventory.application.port.in.ReserveStockUseCase;
import com.ecommerce.inventory.domain.exception.InsufficientStockException;
import com.ecommerce.inventory.domain.exception.InvalidQuantityException;
import com.ecommerce.inventory.domain.exception.InvalidStockOperationException;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryGrpcServiceImpl extends InventoryGrpcServiceGrpc.InventoryGrpcServiceImplBase {

    private final CheckStockUseCase checkStockUseCase;
    private final ReserveStockUseCase reserveStockUseCase;

    @Override
    public void checkStock(CheckStockRequest request, StreamObserver<CheckStockResponse> responseObserver) {
        try {
            List<CheckStockUseCase.StockCheckItem> items = request.getItemsList().stream()
                    .map(i -> new CheckStockUseCase.StockCheckItem(i.getProductId(), i.getQuantity()))
                    .toList();

            CheckStockUseCase.StockCheckResult result = checkStockUseCase.checkStock(items);

            List<StockAvailability> availability = result.items().stream()
                    .map(a -> StockAvailability.newBuilder()
                            .setProductId(a.productId())
                            .setRequested(a.requested())
                            .setAvailable(a.available())
                            .setSufficient(a.sufficient())
                            .build())
                    .toList();

            responseObserver.onNext(CheckStockResponse.newBuilder()
                    .setAvailable(result.allAvailable())
                    .addAllAvailability(availability)
                    .build());
            responseObserver.onCompleted();

        } catch (InvalidQuantityException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            log.error("gRPC checkStock failed", e);
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }

    @Override
    public void reserveStock(ReserveStockRequest request, StreamObserver<ReserveStockResponse> responseObserver) {
        try {
            List<ReserveStockUseCase.ReservationItem> items = request.getItemsList().stream()
                    .map(i -> new ReserveStockUseCase.ReservationItem(i.getProductId(), i.getQuantity()))
                    .toList();

            ReserveStockUseCase.ReservationResult result =
                    reserveStockUseCase.reserve(request.getOrderId(), "", java.math.BigDecimal.ZERO, items);

            responseObserver.onNext(ReserveStockResponse.newBuilder()
                    .setSuccess(result.success())
                    .setReservationId(result.reservationId() != null ? result.reservationId() : "")
                    .setErrorMessage(result.errorMessage() != null ? result.errorMessage() : "")
                    .build());
            responseObserver.onCompleted();

        } catch (InsufficientStockException | InvalidStockOperationException e) {
            responseObserver.onError(Status.FAILED_PRECONDITION.withDescription(e.getMessage()).asRuntimeException());
        } catch (InvalidQuantityException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT.withDescription(e.getMessage()).asRuntimeException());
        } catch (Exception e) {
            log.error("gRPC reserveStock failed", e);
            responseObserver.onError(Status.INTERNAL.withDescription(e.getMessage()).asRuntimeException());
        }
    }
}
