package com.ecommerce.payment.adapter.out.persistence;

import com.ecommerce.payment.adapter.out.persistence.entity.IdempotencyEntity;
import com.ecommerce.payment.adapter.out.persistence.entity.PaymentEntity;
import com.ecommerce.payment.domain.model.IdempotencyRecord;
import com.ecommerce.payment.domain.model.Payment;
import com.ecommerce.payment.domain.model.PaymentStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(target = "status", expression = "java(payment.getStatus().name())")
    PaymentEntity toEntity(Payment payment);

    default Payment toDomain(PaymentEntity entity) {
        return new Payment(
                entity.getId(),
                entity.getOrderId(),
                entity.getUserId(),
                entity.getAmount(),
                PaymentStatus.valueOf(entity.getStatus()),
                entity.getFailureReason(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    IdempotencyEntity toEntity(IdempotencyRecord record);

    IdempotencyRecord toDomain(IdempotencyEntity entity);
}
