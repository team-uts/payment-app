package dev.teamuts.payment.persistence.reconciliation.mapper;

import dev.teamuts.payment.domain.reconciliation.model.PaymentReconciliationDiscrepancy;
import dev.teamuts.payment.persistence.reconciliation.entity.PaymentReconciliationDiscrepancyJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class PaymentReconciliationDiscrepancyConverter {
  public PaymentReconciliationDiscrepancyJpaEntity convertToJpaEntity(
      PaymentReconciliationDiscrepancy model) {
    return PaymentReconciliationDiscrepancyJpaEntity.newEntity(model);
  }

  public PaymentReconciliationDiscrepancy convertToDomainModel(
      PaymentReconciliationDiscrepancyJpaEntity entity) {
    return PaymentReconciliationDiscrepancy.fromDatabase(
        entity.getId(),
        entity.getTargetDate(),
        entity.getResultType(),
        entity.getReconciliationType(),
        entity.getServiceType(),
        entity.getMemberId(),
        entity.getPaymentId(),
        entity.getAmount(),
        entity.getCurrency(),
        entity.getPayMethodType(),
        entity.getExtPayProvider(),
        entity.getExtPayTransactionId(),
        entity.getPayCompletedAt());
  }
}
