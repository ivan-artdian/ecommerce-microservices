package com.ecommerce.payment.adapter.out.persistence;

import com.ecommerce.payment.adapter.out.persistence.entity.IdempotencyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

interface JpaIdempotencyRepository extends JpaRepository<IdempotencyEntity, String> {}
