package dev.teamuts.payment.persistence.reconciliation.repository;

import dev.teamuts.payment.persistence.reconciliation.entity.PaymentReconciliationResultJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentReconciliationResultRepository
    extends JpaRepository<PaymentReconciliationResultJpaEntity, Long> {}
