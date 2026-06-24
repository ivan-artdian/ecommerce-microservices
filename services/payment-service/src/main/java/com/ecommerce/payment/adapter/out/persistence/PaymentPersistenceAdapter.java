package com.ecommerce.payment.adapter.out.persistence;

import com.ecommerce.payment.application.port.out.IdempotencyRepository;
import com.ecommerce.payment.application.port.out.PaymentRepository;
import com.ecommerce.payment.domain.model.IdempotencyRecord;
import com.ecommerce.payment.domain.model.Payment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
class PaymentPersistenceAdapter implements PaymentRepository, IdempotencyRepository {

    private final JpaPaymentRepository jpaPaymentRepository;
    private final JpaIdempotencyRepository jpaIdempotencyRepository;
    private final PaymentMapper mapper;

    @Override
    public Payment save(Payment payment) {
        return mapper.toDomain(jpaPaymentRepository.save(mapper.toEntity(payment)));
    }

    @Override
    public Optional<Payment> findById(String id) {
        return jpaPaymentRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Payment> findByOrderId(String orderId) {
        return jpaPaymentRepository.findByOrderId(orderId).map(mapper::toDomain);
    }

    @Override
    public Optional<IdempotencyRecord> findByKey(String key) {
        return jpaIdempotencyRepository.findById(key).map(mapper::toDomain);
    }

    @Override
    public void save(IdempotencyRecord record) {
        jpaIdempotencyRepository.save(mapper.toEntity(record));
    }
}
