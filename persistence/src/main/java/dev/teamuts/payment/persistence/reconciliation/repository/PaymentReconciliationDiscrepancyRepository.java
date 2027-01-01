package dev.teamuts.payment.persistence.reconciliation.repository;

import dev.teamuts.payment.persistence.reconciliation.entity.PaymentReconciliationDiscrepancyJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentReconciliationDiscrepancyRepository
    extends JpaRepository<PaymentReconciliationDiscrepancyJpaEntity, Long> {}
