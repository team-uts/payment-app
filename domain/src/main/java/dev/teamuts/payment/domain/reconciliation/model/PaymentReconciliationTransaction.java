package dev.teamuts.payment.domain.reconciliation.model;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.reconciliation.constant.ReconciliationTransactionType;
import dev.teamuts.shared.domain.annotation.DomainModel;
import dev.teamuts.shared.domain.constant.ModelSourceType;
import dev.teamuts.shared.domain.model.BaseIdentifiableModel;
import dev.teamuts.shared.domain.model.Money;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@DomainModel
@Getter
public class PaymentReconciliationTransaction extends BaseIdentifiableModel<Long> {
  private final LocalDate targetDate;
  private final ExternalPayProviderType extPayProvider;
  private final ReconciliationTransactionType transactionType;
  private final Money amount;
  private final String extTransactionId;
  private final ZonedDateTime extTransactedAt;
  private final Long paymentId;
  private final String extOrderNum;
  private final String transactionStatus;

  @Builder(access = AccessLevel.PRIVATE, toBuilder = true)
  private PaymentReconciliationTransaction(
      @Builder.ObtainVia(method = "getId") Long id,
      @Builder.ObtainVia(method = "getSourceType") ModelSourceType sourceType,
      LocalDate targetDate,
      ExternalPayProviderType extPayProvider,
      ReconciliationTransactionType transactionType,
      Money amount,
      String extTransactionId,
      ZonedDateTime extTransactedAt,
      Long paymentId,
      String extOrderNum,
      String transactionStatus) {
    super(id, sourceType);
    this.targetDate = targetDate;
    this.extPayProvider = extPayProvider;
    this.transactionType = transactionType;
    this.amount = amount;
    this.extTransactionId = extTransactionId;
    this.extTransactedAt = extTransactedAt;
    this.paymentId = paymentId;
    this.extOrderNum = extOrderNum;
    this.transactionStatus = transactionStatus;
  }

  public static PaymentReconciliationTransaction fromDatabase(
      Long id,
      LocalDate targetDate,
      ExternalPayProviderType extPayProvider,
      ReconciliationTransactionType transactionType,
      Money amount,
      String extTransactionId,
      ZonedDateTime extTransactedAt,
      Long paymentId,
      String extOrderNum,
      String transactionStatus) {
    return PaymentReconciliationTransaction.builder()
        .id(id)
        .sourceType(ModelSourceType.DATABASE)
        .targetDate(targetDate)
        .extPayProvider(extPayProvider)
        .transactionType(transactionType)
        .amount(amount)
        .extTransactionId(extTransactionId)
        .extTransactedAt(extTransactedAt)
        .paymentId(paymentId)
        .extOrderNum(extOrderNum)
        .transactionStatus(transactionStatus)
        .build();
  }
}
