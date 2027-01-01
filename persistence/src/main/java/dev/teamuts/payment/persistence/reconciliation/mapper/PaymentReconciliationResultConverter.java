package dev.teamuts.payment.persistence.reconciliation.mapper;

import dev.teamuts.payment.domain.reconciliation.model.PaymentReconciliationResult;
import dev.teamuts.payment.persistence.reconciliation.entity.PaymentReconciliationResultJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class PaymentReconciliationResultConverter {
  public PaymentReconciliationResultJpaEntity convertToJpaEntity(
      PaymentReconciliationResult model) {
    return PaymentReconciliationResultJpaEntity.newEntity(model);
  }

  public PaymentReconciliationResult convertToDomainModel(
      PaymentReconciliationResultJpaEntity entity) {
    return PaymentReconciliationResult.fromDatabase(
        entity.getId(),
        entity.getTargetDate(),
        entity.getReconciliationType(),
        entity.getExtPayProvider(),
        entity.getServiceType(),
        entity.getPaidAmount(),
        entity.getExtPaidAmount(),
        entity.getCurrency(),
        entity.getPaidCount(),
        entity.getExtPaidCount());
  }
}
