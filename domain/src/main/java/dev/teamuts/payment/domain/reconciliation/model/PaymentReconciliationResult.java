package dev.teamuts.payment.domain.reconciliation.model;

import dev.teamuts.payment.domain.order.constant.AppServiceType;
import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.reconciliation.constant.ReconciliationType;
import dev.teamuts.shared.domain.annotation.DomainModel;
import dev.teamuts.shared.domain.constant.Currency;
import dev.teamuts.shared.domain.constant.ModelSourceType;
import dev.teamuts.shared.domain.model.BaseIdentifiableModel;
import dev.teamuts.shared.domain.model.Money;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@DomainModel
@Getter
public class PaymentReconciliationResult extends BaseIdentifiableModel<Long> {
  private final LocalDate targetDate;
  private final ReconciliationType reconciliationType;
  private final ExternalPayProviderType extPayProvider;
  private final AppServiceType serviceType;
  private final Money paidAmount;
  private final Money extPaidAmount;
  private final int paidCount;
  private final int extPaidCount;

  @Builder(access = AccessLevel.PRIVATE, toBuilder = true)
  private PaymentReconciliationResult(
      @Builder.ObtainVia(method = "getId") Long id,
      @Builder.ObtainVia(method = "getSourceType") ModelSourceType sourceType,
      LocalDate targetDate,
      ReconciliationType reconciliationType,
      ExternalPayProviderType extPayProvider,
      AppServiceType serviceType,
      Money paidAmount,
      Money extPaidAmount,
      int paidCount,
      int extPaidCount) {
    super(id, sourceType);
    this.targetDate = targetDate;
    this.reconciliationType = reconciliationType;
    this.extPayProvider = extPayProvider;
    this.serviceType = serviceType;
    this.paidAmount = paidAmount;
    this.extPaidAmount = extPaidAmount;
    this.paidCount = paidCount;
    this.extPaidCount = extPaidCount;
  }

  public static PaymentReconciliationResult fromDatabase(
      Long id,
      LocalDate targetDate,
      ReconciliationType reconciliationType,
      ExternalPayProviderType extPayProvider,
      AppServiceType serviceType,
      BigDecimal paidAmount,
      BigDecimal extPaidAmount,
      Currency currency,
      int paidCount,
      int extPaidCount) {
    return PaymentReconciliationResult.builder()
        .id(id)
        .sourceType(ModelSourceType.DATABASE)
        .targetDate(targetDate)
        .reconciliationType(reconciliationType)
        .extPayProvider(extPayProvider)
        .serviceType(serviceType)
        .paidAmount(Money.of(paidAmount, currency))
        .extPaidAmount(Money.of(extPaidAmount, currency))
        .paidCount(paidCount)
        .extPaidCount(extPaidCount)
        .build();
  }

  public Currency getCurrency() {
    return paidAmount.getCurrency();
  }
}
