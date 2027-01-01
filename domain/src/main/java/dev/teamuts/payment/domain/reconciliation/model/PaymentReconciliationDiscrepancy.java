package dev.teamuts.payment.domain.reconciliation.model;

import dev.teamuts.payment.domain.order.constant.AppServiceType;
import dev.teamuts.payment.domain.payment.constant.PaymentMethodType;
import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.reconciliation.constant.ReconciliationResultType;
import dev.teamuts.payment.domain.reconciliation.constant.ReconciliationType;
import dev.teamuts.shared.domain.annotation.DomainModel;
import dev.teamuts.shared.domain.constant.Currency;
import dev.teamuts.shared.domain.constant.ModelSourceType;
import dev.teamuts.shared.domain.model.BaseIdentifiableModel;
import dev.teamuts.shared.domain.model.Money;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

@DomainModel
@Getter
public class PaymentReconciliationDiscrepancy extends BaseIdentifiableModel<Long> {
  private final LocalDate targetDate;
  private final ReconciliationResultType resultType;
  private final ReconciliationType reconciliationType;
  private final AppServiceType serviceType;
  private final Long memberId;
  private final Long paymentId;
  private final Money amount;
  private final PaymentMethodType payMethodType;
  private final ExternalPayProviderType extPayProvider;
  private final @Nullable String extPayTransactionId;
  private final @Nullable ZonedDateTime payCompletedAt;

  @Builder(access = AccessLevel.PRIVATE, toBuilder = true)
  private PaymentReconciliationDiscrepancy(
      @Builder.ObtainVia(method = "getId") Long id,
      @Builder.ObtainVia(method = "getSourceType") ModelSourceType sourceType,
      LocalDate targetDate,
      ReconciliationResultType resultType,
      ReconciliationType reconciliationType,
      AppServiceType serviceType,
      Long memberId,
      Long paymentId,
      Money amount,
      PaymentMethodType payMethodType,
      ExternalPayProviderType extPayProvider,
      @Nullable String extPayTransactionId,
      @Nullable ZonedDateTime payCompletedAt) {
    super(id, sourceType);
    this.targetDate = targetDate;
    this.resultType = resultType;
    this.reconciliationType = reconciliationType;
    this.serviceType = serviceType;
    this.memberId = memberId;
    this.paymentId = paymentId;
    this.amount = amount;
    this.payMethodType = payMethodType;
    this.extPayProvider = extPayProvider;
    this.extPayTransactionId = extPayTransactionId;
    this.payCompletedAt = payCompletedAt;
  }

  public static PaymentReconciliationDiscrepancy fromDatabase(
      Long id,
      LocalDate targetDate,
      ReconciliationResultType resultType,
      ReconciliationType reconciliationType,
      AppServiceType serviceType,
      Long memberId,
      Long paymentId,
      BigDecimal amount,
      Currency currency,
      PaymentMethodType payMethodType,
      ExternalPayProviderType extPayProvider,
      @Nullable String extPayTransactionId,
      @Nullable ZonedDateTime payCompletedAt) {
    return PaymentReconciliationDiscrepancy.builder()
        .id(id)
        .sourceType(ModelSourceType.DATABASE)
        .targetDate(targetDate)
        .resultType(resultType)
        .reconciliationType(reconciliationType)
        .serviceType(serviceType)
        .memberId(memberId)
        .paymentId(paymentId)
        .amount(Money.of(amount, currency))
        .payMethodType(payMethodType)
        .extPayProvider(extPayProvider)
        .extPayTransactionId(extPayTransactionId)
        .payCompletedAt(payCompletedAt)
        .build();
  }
}
