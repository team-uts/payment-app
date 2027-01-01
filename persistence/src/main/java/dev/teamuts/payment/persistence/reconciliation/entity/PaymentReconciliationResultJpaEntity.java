package dev.teamuts.payment.persistence.reconciliation.entity;

import dev.teamuts.payment.domain.order.constant.AppServiceType;
import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.reconciliation.constant.ReconciliationType;
import dev.teamuts.payment.domain.reconciliation.model.PaymentReconciliationResult;
import dev.teamuts.payment.persistence.common.entity.BaseTimeEntity;
import dev.teamuts.shared.domain.constant.Currency;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;

@DynamicUpdate
@Entity
@Table(catalog = "payment", name = "payment_reconciliation_results")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
public class PaymentReconciliationResultJpaEntity extends BaseTimeEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "target_date", nullable = false)
  private LocalDate targetDate;

  @Enumerated(EnumType.STRING)
  @Column(name = "reconciliation_type", nullable = false, length = 32)
  private ReconciliationType reconciliationType;

  @Enumerated(EnumType.STRING)
  @Column(name = "ext_pay_provider", nullable = false, length = 32)
  private ExternalPayProviderType extPayProvider;

  @Enumerated(EnumType.STRING)
  @Column(name = "service_type", nullable = false, length = 32)
  private AppServiceType serviceType;

  @Column(name = "paid_amount", nullable = false, precision = 15, scale = 2)
  private BigDecimal paidAmount;

  @Column(name = "ext_paid_amount", nullable = false, precision = 15, scale = 2)
  private BigDecimal extPaidAmount;

  @Enumerated(EnumType.STRING)
  @Column(name = "currency", nullable = false, columnDefinition = "CHAR(3)", length = 3)
  private Currency currency;

  @Column(name = "paid_count", nullable = false)
  private int paidCount;

  @Column(name = "ext_paid_count", nullable = false)
  private int extPaidCount;

  public static PaymentReconciliationResultJpaEntity newEntity(PaymentReconciliationResult model) {
    return PaymentReconciliationResultJpaEntity.builder()
        .targetDate(model.getTargetDate())
        .reconciliationType(model.getReconciliationType())
        .extPayProvider(model.getExtPayProvider())
        .serviceType(model.getServiceType())
        .paidAmount(model.getPaidAmount().getValue())
        .extPaidAmount(model.getExtPaidAmount().getValue())
        .currency(model.getCurrency())
        .paidCount(model.getPaidCount())
        .extPaidCount(model.getExtPaidCount())
        .build();
  }
}
