package dev.teamuts.payment.persistence.reconciliation.entity;

import dev.teamuts.payment.domain.order.constant.AppServiceType;
import dev.teamuts.payment.domain.payment.constant.PaymentMethodType;
import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.reconciliation.constant.ReconciliationResultType;
import dev.teamuts.payment.domain.reconciliation.constant.ReconciliationType;
import dev.teamuts.payment.domain.reconciliation.model.PaymentReconciliationDiscrepancy;
import dev.teamuts.payment.persistence.common.entity.BaseTimeEntity;
import dev.teamuts.shared.domain.constant.Currency;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;

@DynamicUpdate
@Entity
@Table(catalog = "payment", name = "payment_reconciliation_discrepancies")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
public class PaymentReconciliationDiscrepancyJpaEntity extends BaseTimeEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "target_date", nullable = false)
  private LocalDate targetDate;

  @Enumerated(EnumType.STRING)
  @Column(name = "result_type", nullable = false, length = 32)
  private ReconciliationResultType resultType;

  @Enumerated(EnumType.STRING)
  @Column(name = "reconciliation_type", nullable = false, length = 32)
  private ReconciliationType reconciliationType;

  @Enumerated(EnumType.STRING)
  @Column(name = "service_type", nullable = false, length = 32)
  private AppServiceType serviceType;

  @Column(name = "member_id", nullable = false)
  private Long memberId;

  @Column(name = "payment_id", nullable = false)
  private Long paymentId;

  @Column(name = "amount", nullable = false, precision = 15, scale = 2)
  private BigDecimal amount;

  @Enumerated(EnumType.STRING)
  @Column(name = "currency", nullable = false, columnDefinition = "CHAR(3)", length = 3)
  private Currency currency;

  @Enumerated(EnumType.STRING)
  @Column(name = "payment_method_type", nullable = false, length = 32)
  private PaymentMethodType payMethodType;

  @Enumerated(EnumType.STRING)
  @Column(name = "ext_pay_provider", nullable = false, length = 32)
  private ExternalPayProviderType extPayProvider;

  @Column(name = "ext_pay_transaction_id", length = 64)
  private String extPayTransactionId;

  @Column(name = "pay_completed_at")
  private ZonedDateTime payCompletedAt;

  public static PaymentReconciliationDiscrepancyJpaEntity newEntity(
      PaymentReconciliationDiscrepancy model) {
    return PaymentReconciliationDiscrepancyJpaEntity.builder()
        .targetDate(model.getTargetDate())
        .resultType(model.getResultType())
        .reconciliationType(model.getReconciliationType())
        .serviceType(model.getServiceType())
        .memberId(model.getMemberId())
        .paymentId(model.getPaymentId())
        .amount(model.getAmount().getValue())
        .currency(model.getAmount().getCurrency())
        .payMethodType(model.getPayMethodType())
        .extPayProvider(model.getExtPayProvider())
        .extPayTransactionId(model.getExtPayTransactionId())
        .payCompletedAt(model.getPayCompletedAt())
        .build();
  }
}
