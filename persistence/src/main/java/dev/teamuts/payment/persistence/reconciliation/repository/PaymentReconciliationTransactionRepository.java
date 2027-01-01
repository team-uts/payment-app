package dev.teamuts.payment.persistence.reconciliation.repository;

import dev.teamuts.payment.persistence.reconciliation.entity.PaymentReconciliationTransactionJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentReconciliationTransactionRepository
    extends JpaRepository<PaymentReconciliationTransactionJpaEntity, Long> {}
