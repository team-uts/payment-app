package dev.teamuts.payment.persistence.payment.adapter;

import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import dev.teamuts.payment.domain.payment.port.persistence.PaymentTransactionUpdatePort;
import dev.teamuts.payment.persistence.payment.entity.PaymentTransactionJpaEntity;
import dev.teamuts.payment.persistence.payment.repository.PaymentTransactionRepository;
import dev.teamuts.shared.data.PersistenceException;
import dev.teamuts.shared.data.annotation.AppTransactional;
import dev.teamuts.shared.domain.annotation.PersistenceAdapter;
import lombok.RequiredArgsConstructor;

@PersistenceAdapter
@RequiredArgsConstructor
@AppTransactional
public class PaymentTransactionUpdateAdapter implements PaymentTransactionUpdatePort {
  private final PaymentTransactionRepository paymentTransactionRepository;

  @Override
  public void updatePgTransactionInfo(PaymentTransaction transaction) {
    PaymentTransactionJpaEntity entity =
        paymentTransactionRepository
            .findLockById(transaction.getId())
            .orElseThrow(() -> PersistenceException.notFound(transaction));

    entity.updateExtTransactionInfo(
        transaction.getExtPayTransactionId(),
        transaction.getExtPayCompletedAt(),
        transaction.getExtResponseCode(),
        transaction.getExtErrorCode(),
        transaction.getExtErrorMessage(),
        transaction.getDetailMessage(),
        transaction.getStatus());
  }

  @Override
  public void updateDetailMessage(PaymentTransaction transaction) {
    PaymentTransactionJpaEntity entity =
        paymentTransactionRepository
            .findLockById(transaction.getId())
            .orElseThrow(() -> PersistenceException.notFound(transaction));

    entity.updateDetailMessage(transaction.getDetailMessage());
  }

  @Override
  public void updateStatus(PaymentTransaction transaction) {
    PaymentTransactionJpaEntity entity =
        paymentTransactionRepository
            .findLockById(transaction.getId())
            .orElseThrow(() -> PersistenceException.notFound(transaction));

    entity.updateStatus(transaction.getStatus());
  }

  @Override
  public void updatePayInfo(PaymentTransaction transaction) {
    PaymentTransactionJpaEntity entity =
        paymentTransactionRepository
            .findLockById(transaction.getId())
            .orElseThrow(() -> PersistenceException.notFound(transaction));

    entity.updatePayInfo(
        transaction.getExtPayTransactionId(),
        transaction.getStatus(),
        transaction.getPayMethodId(),
        transaction.getPayMethodType(),
        transaction.getExtPayProvider(),
        transaction.getAmount().getValue(),
        transaction.getAmount().getCurrency());
  }
}
