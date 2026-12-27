package dev.teamuts.payment.persistence.payment.entity;

import static dev.teamuts.shared.data.constant.DatabaseNaming.PREFIX_INDEX;

import dev.teamuts.payment.domain.order.constant.AppServiceType;
import dev.teamuts.payment.domain.payment.constant.PaySequenceType;
import dev.teamuts.payment.domain.payment.constant.PaymentMethodType;
import dev.teamuts.payment.domain.payment.constant.PaymentTransactionStatus;
import dev.teamuts.payment.domain.payment.constant.PaymentType;
import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.persistence.common.entity.BaseTimeEntity;
import dev.teamuts.shared.domain.constant.Currency;
import jakarta.persistence.*;
import java.math.BigDecimal;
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
    name = "payment_transactions",
    indexes = {
      @Index(name = PREFIX_INDEX + "_pt_memberid", columnList = "member_id"),
      @Index(name = PREFIX_INDEX + "_pt_paymentid", columnList = "payment_id"),
      @Index(name = PREFIX_INDEX + "_pt_orderid", columnList = "order_id"),
    })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Builder(access = AccessLevel.PRIVATE)
public class PaymentTransactionJpaEntity extends BaseTimeEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "member_id", nullable = false)
  private Long memberId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "payment_id", referencedColumnName = "id")
  private PaymentJpaEntity payment;

  @Column(name = "order_id", nullable = false)
  private Long orderId;

  @Column(
      name = "ext_order_no",
      nullable = false,
      updatable = false,
      comment = "external order number")
  private String extOrderNum;

  @Column(name = "payment_method_id")
  private Long payMethodId;

  @Enumerated(EnumType.STRING)
  @Column(name = "payment_method_type", nullable = false)
  private PaymentMethodType payMethodType;

  @Enumerated(EnumType.STRING)
  @Column(name = "service_type", nullable = false)
  private AppServiceType serviceType;

  @Enumerated(EnumType.STRING)
  @Column(name = "payment_type", nullable = false)
  private PaymentType paymentType;

  @Column(name = "amount", nullable = false)
  private BigDecimal amount;

  @Enumerated(EnumType.STRING)
  @Column(name = "currency", columnDefinition = "CHAR(3)", nullable = false, length = 3)
  private Currency currency;

  @Enumerated(EnumType.STRING)
  @Column(name = "ext_pay_provider", nullable = false)
  private ExternalPayProviderType extPayProvider;

  @Column(name = "ext_pay_transaction_id")
  private String extPayTransactionId;

  @Column(name = "ext_response_code")
  private String extResponseCode;

  @Column(name = "ext_error_code")
  private String extErrorCode;

  @Column(name = "ext_error_message")
  private String extErrorMessage;

  @Column(name = "pay_completed_at", comment = "app pay completed at")
  private ZonedDateTime payCompletedAt;

  @Column(name = "pg_reconciled_at", comment = "external pg completed at for reconciliation")
  private ZonedDateTime pgReconciledAt;

  @Column(name = "detail_message")
  private String detailMessage;

  @Enumerated(EnumType.STRING)
  @Column(name = "status", nullable = false)
  private PaymentTransactionStatus status;

  @Enumerated(EnumType.STRING)
  @Column(name = "seq_type", nullable = false)
  private PaySequenceType sequenceType;

  public static PaymentTransactionJpaEntity newEntity(
      PaymentTransaction paymentTransaction, PaymentJpaEntity payment) {
    return PaymentTransactionJpaEntity.builder()
        .memberId(paymentTransaction.getMemberId())
        .payment(payment)
        .orderId(paymentTransaction.getOrderId())
        .extOrderNum(paymentTransaction.getExtOrderNum())
        .payMethodId(paymentTransaction.getPayMethodId())
        .payMethodType(paymentTransaction.getPayMethodType())
        .serviceType(paymentTransaction.getServiceType())
        .paymentType(paymentTransaction.getPaymentType())
        .amount(paymentTransaction.getAmount().getValue())
        .currency(paymentTransaction.getAmount().getCurrency())
        .extPayProvider(paymentTransaction.getExtPayProvider())
        .extPayTransactionId(paymentTransaction.getExtPayTransactionId())
        .extResponseCode(paymentTransaction.getExtResponseCode())
        .extErrorCode(paymentTransaction.getExtErrorCode())
        .extErrorMessage(paymentTransaction.getExtErrorMessage())
        .payCompletedAt(paymentTransaction.getPayCompletedAt())
        .pgReconciledAt(paymentTransaction.getPgReconciledAt())
        .detailMessage(paymentTransaction.getDetailMessage())
        .status(paymentTransaction.getStatus())
        .sequenceType(paymentTransaction.getSequenceType())
        .build();
  }

  public void updateExtTransactionInfo(
      String extPayTransactionId,
      ZonedDateTime extPayCompletedAt,
      String extResponseCode,
      String extErrorCode,
      String extErrorMessage,
      String detailMessage,
      PaymentTransactionStatus status) {
    this.extPayTransactionId = extPayTransactionId;
    this.payCompletedAt = extPayCompletedAt;
    this.extResponseCode = extResponseCode;
    this.extErrorCode = extErrorCode;
    this.extErrorMessage = extErrorMessage;
    this.detailMessage = detailMessage;
    this.status = status;
  }

  public void updateDetailMessage(String detailMessage) {
    this.detailMessage = detailMessage;
  }

  public void updateStatus(PaymentTransactionStatus status) {
    this.status = status;
  }

  public void updatePayInfo(
      String extPayTransactionId,
      PaymentTransactionStatus status,
      Long payMethodId,
      PaymentMethodType payMethodType,
      ExternalPayProviderType extPayProvider,
      BigDecimal amount,
      Currency currency) {
    this.extPayTransactionId = extPayTransactionId;
    this.status = status;
    this.payMethodId = payMethodId;
    this.payMethodType = payMethodType;
    this.extPayProvider = extPayProvider;
    this.amount = amount;
    this.currency = currency;
  }
}
