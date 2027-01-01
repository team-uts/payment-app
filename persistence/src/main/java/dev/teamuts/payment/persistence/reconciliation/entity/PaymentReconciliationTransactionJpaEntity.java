package dev.teamuts.payment.persistence.reconciliation.entity;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.reconciliation.constant.ReconciliationTransactionType;
import dev.teamuts.payment.domain.reconciliation.model.PaymentReconciliationTransaction;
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
@Table(
    catalog = "payment",
    name = "payment_reconciliation_transactions",
    indexes = {
      @Index(name = "ix_prt_targetdate", columnList = "target_date"),
      @Index(name = "ix_prt_extpaytransactedat", columnList = "ext_transacted_at")
    })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
public class PaymentReconciliationTransactionJpaEntity extends BaseTimeEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "target_date", nullable = false)
  private LocalDate targetDate;

  @Enumerated(EnumType.STRING)
  @Column(name = "ext_pay_provider", nullable = false, length = 32)
  private ExternalPayProviderType extPayProvider;

  @Enumerated(EnumType.STRING)
  @Column(name = "transaction_type", nullable = false, length = 32)
  private ReconciliationTransactionType transactionType;

  @Column(name = "amount", nullable = false, precision = 15, scale = 2)
  private BigDecimal amount;

  @Enumerated(EnumType.STRING)
  @Column(name = "currency", nullable = false, columnDefinition = "CHAR(3)", length = 3)
  private Currency currency;

  @Column(name = "ext_transaction_id", nullable = false, length = 64)
  private String extTransactionId;

  @Column(name = "ext_transacted_at", nullable = false)
  private ZonedDateTime extTransactedAt;

  @Column(name = "payment_id", nullable = false)
  private Long paymentId;

  @Column(name = "ext_order_no", nullable = false, length = 64)
  private String extOrderNum;

  @Column(name = "transaction_status", nullable = false, length = 32)
  private String transactionStatus;

  public static PaymentReconciliationTransactionJpaEntity newEntity(
      PaymentReconciliationTransaction model) {
    return PaymentReconciliationTransactionJpaEntity.builder()
        .targetDate(model.getTargetDate())
        .extPayProvider(model.getExtPayProvider())
        .transactionType(model.getTransactionType())
        .amount(model.getAmount().getValue())
        .currency(model.getAmount().getCurrency())
        .extTransactionId(model.getExtTransactionId())
        .extTransactedAt(model.getExtTransactedAt())
        .paymentId(model.getPaymentId())
        .extOrderNum(model.getExtOrderNum())
        .transactionStatus(model.getTransactionStatus())
        .build();
  }
}
