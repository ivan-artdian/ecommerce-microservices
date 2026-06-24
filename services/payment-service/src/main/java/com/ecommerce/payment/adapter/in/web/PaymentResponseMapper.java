package com.ecommerce.payment.adapter.in.web;

import com.ecommerce.payment.adapter.in.web.dto.PaymentResponse;
import com.ecommerce.payment.domain.model.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentResponseMapper {

    @Mapping(target = "status", expression = "java(payment.getStatus().name())")
    PaymentResponse toResponse(Payment payment);
}
