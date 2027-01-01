package dev.teamuts.payment.persistence.reconciliation.mapper;

import dev.teamuts.payment.domain.reconciliation.model.PaymentReconciliationTransaction;
import dev.teamuts.payment.persistence.reconciliation.entity.PaymentReconciliationTransactionJpaEntity;
import dev.teamuts.shared.domain.model.Money;
import org.springframework.stereotype.Component;

@Component
public class PaymentReconciliationTransactionConverter {
  public PaymentReconciliationTransactionJpaEntity convertToJpaEntity(
      PaymentReconciliationTransaction model) {
    return PaymentReconciliationTransactionJpaEntity.newEntity(model);
  }

  public PaymentReconciliationTransaction convertToDomainModel(
      PaymentReconciliationTransactionJpaEntity entity) {
    return PaymentReconciliationTransaction.fromDatabase(
        entity.getId(),
        entity.getTargetDate(),
        entity.getExtPayProvider(),
        entity.getTransactionType(),
        Money.of(entity.getAmount(), entity.getCurrency()),
        entity.getExtTransactionId(),
        entity.getExtTransactedAt(),
        entity.getPaymentId(),
        entity.getExtOrderNum(),
        entity.getTransactionStatus());
  }
}
