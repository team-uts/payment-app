package dev.teamuts.payment.domain.payment.model;

import dev.teamuts.payment.domain.event.model.OutboxEvent;
import dev.teamuts.payment.domain.order.constant.AppServiceType;
import dev.teamuts.payment.domain.order.model.Order;
import dev.teamuts.payment.domain.payment.constant.PaymentMethodType;
import dev.teamuts.payment.domain.payment.constant.PaymentStatus;
import dev.teamuts.payment.domain.payment.constant.PaymentType;
import dev.teamuts.payment.domain.payment.error.PaymentErrorCode;
import dev.teamuts.payment.domain.payment.error.PaymentException;
import dev.teamuts.payment.domain.payment.model.sub.PaymentAmounts;
import dev.teamuts.payment.domain.payment.model.sub.PaymentRequest;
import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.shared.domain.annotation.DomainModel;
import dev.teamuts.shared.domain.constant.Currency;
import dev.teamuts.shared.domain.constant.ModelSourceType;
import dev.teamuts.shared.domain.model.BaseIdentifiableModel;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.Delegate;
import org.jspecify.annotations.Nullable;
import org.springframework.util.Assert;

@DomainModel
@Getter
public class Payment extends BaseIdentifiableModel<Long> {
  private final Long orderId;
  private final String extOrderNum;
  private final Long memberId;
  private final AppServiceType serviceType;
  private final PaymentType paymentType;

  @Delegate private PaymentStatus status;

  @Delegate(excludes = PaymentAmounts.AmountComparable.class)
  private PaymentAmounts amounts;

  @Nullable private Long payMethodId;
  private PaymentMethodType payMethodType;
  private ExternalPayProviderType extPayProvider;
  @Nullable private ZonedDateTime payCompletedAt;

  @Getter(AccessLevel.NONE)
  private OutboxEvent outboxEvent;

  @Getter(AccessLevel.NONE)
  private PaymentTransactions transactions;

  @Builder(access = AccessLevel.PRIVATE, toBuilder = true)
  private Payment(
      @Builder.ObtainVia(method = "getId") Long id,
      @Builder.ObtainVia(method = "getSourceType") ModelSourceType sourceType,
      Long orderId,
      String extOrderNum,
      Long memberId,
      AppServiceType serviceType,
      PaymentType paymentType,
      PaymentStatus status,
      PaymentAmounts amounts,
      @Nullable Long payMethodId,
      PaymentMethodType payMethodType,
      ExternalPayProviderType extPayProvider,
      @Nullable ZonedDateTime payCompletedAt,
      OutboxEvent outboxEvent,
      PaymentTransactions transactions) {
    super(id, sourceType);
    this.orderId = orderId;
    this.extOrderNum = extOrderNum;
    this.memberId = memberId;
    this.serviceType = serviceType;
    this.paymentType = paymentType;
    this.status = status;
    this.amounts = amounts;
    this.payMethodId = payMethodId;
    this.payMethodType = payMethodType;
    this.extPayProvider = extPayProvider;
    this.payCompletedAt = payCompletedAt;
    this.outboxEvent = outboxEvent;
    this.transactions = transactions;
  }

  public static Payment initPay(
      Order order, PaymentMethod paymentMethod, PaymentRequest paymentRequest) {
    Assert.notNull(order, "order cannot be null");
    Assert.notNull(paymentRequest, "paymentRequest cannot be null");
    Assert.notNull(paymentMethod, "paymentMethod cannot be null");

    if (order.hasLessAmountThan(paymentRequest.getTotalAmount())) {
      throw PaymentException.of(PaymentErrorCode.CANNOT_BE_GENERATED, order.getExtOrderNum());
    }

    return Payment.builder()
        .sourceType(ModelSourceType.LOGIC)
        .orderId(order.getId())
        .extOrderNum(order.getExtOrderNum())
        .memberId(order.getMemberId())
        .serviceType(order.getServiceType())
        .paymentType(paymentRequest.getPaymentType())
        .status(PaymentStatus.INIT)
        .amounts(paymentRequest.getAmounts())
        .payMethodId(paymentMethod.getId())
        .payMethodType(paymentMethod.getMethodType())
        .extPayProvider(paymentMethod.getExtPayProviderType())
        .payCompletedAt(null)
        .build();
  }

  public static Payment initOnlyPoint(Order order, PaymentRequest paymentRequest) {
    Assert.notNull(order, "order cannot be null");
    Assert.notNull(paymentRequest, "paymentRequest cannot be null");

    if (order.hasLessAmountThan(paymentRequest.getTotalAmount())
        && paymentRequest.hasNotOnlyPointUsage()) {
      throw PaymentException.of(
          PaymentErrorCode.ONLY_FOR_POINT_CANNOT_BE_GENERATED, order.getExtOrderNum());
    }

    return Payment.builder()
        .sourceType(ModelSourceType.LOGIC)
        .orderId(order.getId())
        .extOrderNum(order.getExtOrderNum())
        .memberId(order.getMemberId())
        .serviceType(order.getServiceType())
        .paymentType(paymentRequest.getPaymentType())
        .status(PaymentStatus.INIT)
        .amounts(paymentRequest.getAmounts())
        .payMethodId(null) // when only point usage, payment method id > null
        .payMethodType(PaymentMethodType.POINT)
        .extPayProvider(ExternalPayProviderType.NONE)
        .payCompletedAt(null)
        .build();
  }

  public static Payment fromDatabase(
      Long id,
      Long orderId,
      String extOrderNum,
      Long memberId,
      AppServiceType serviceType,
      PaymentType paymentType,
      PaymentStatus status,
      ExternalPayProviderType extPayProvider,
      ZonedDateTime payCompletedAt,
      BigDecimal payAmount,
      BigDecimal pointAmount,
      Currency currency,
      Long payMethodId,
      PaymentMethodType payMethodType) {
    return Payment.builder()
        .id(id)
        .sourceType(ModelSourceType.DATABASE)
        .orderId(orderId)
        .extOrderNum(extOrderNum)
        .memberId(memberId)
        .serviceType(serviceType)
        .paymentType(paymentType)
        .status(status)
        .extPayProvider(extPayProvider)
        .payCompletedAt(payCompletedAt)
        .amounts(PaymentAmounts.of(payAmount, pointAmount, currency))
        .payMethodId(payMethodId)
        .payMethodType(payMethodType)
        .build();
  }

  public static Payment fromDatabaseWithAllAssociations(
      Long id,
      Long orderId,
      String extOrderNum,
      Long memberId,
      AppServiceType serviceType,
      PaymentType paymentType,
      PaymentStatus status,
      ExternalPayProviderType extPayProvider,
      ZonedDateTime payCompletedAt,
      BigDecimal payAmount,
      BigDecimal pointAmount,
      Currency currency,
      Long payMethodId,
      PaymentMethodType payMethodType,
      OutboxEvent outboxEvent,
      List<PaymentTransaction> transactions) {
    return Payment.builder()
        .id(id)
        .sourceType(ModelSourceType.DATABASE)
        .orderId(orderId)
        .extOrderNum(extOrderNum)
        .memberId(memberId)
        .serviceType(serviceType)
        .paymentType(paymentType)
        .status(status)
        .extPayProvider(extPayProvider)
        .payCompletedAt(payCompletedAt)
        .amounts(PaymentAmounts.of(payAmount, pointAmount, currency))
        .payMethodId(payMethodId)
        .payMethodType(payMethodType)
        .outboxEvent(outboxEvent)
        .transactions(PaymentTransactions.ofOrEmpty(transactions))
        .build();
  }

  public boolean hasPayTransactions() {
    return !hasNoPayTransactions();
  }

  public boolean hasNoPayTransactions() {
    return this.transactions == null || this.transactions.isEmpty();
  }

  /** {@link PaymentTransactions} status > {@link PaymentStatus} status */
  public void integrateTransactions(PaymentTransactions transactions) {
    this.status = transactions.resolvePaymentStatus();

    injectTransactionsOnlyIfEmpty(transactions);
  }

  public void injectTransactionsOnlyIfEmpty(PaymentTransactions transactions) {
    this.checkPersisted();

    if (hasPayTransactions() || this.status != transactions.resolvePaymentStatus()) {
      throw PaymentException.of(PaymentErrorCode.INVALID_TRANSACTIONS, this.getId());
    }

    this.transactions = transactions;
  }

  public void checkValidOutboxEvent() {
    if (this.outboxEvent == null
        || this.outboxEvent.isNotPersisted()
        || this.outboxEvent.isNotPaymentEvent()) {
      throw PaymentException.of(PaymentErrorCode.INVALID_OUTBOX_EVENT, this.getId());
    }
  }

  public boolean cannotProcessPayTransaction() {
    return hasNoPayAmount() && hasNoPointAmount();
  }

  /** payment -> outbox event link */
  public void linkOutboxEvent(OutboxEvent event) {
    checkPersisted();

    // if it is not completed, cannot link outbox event to prevent publication later.
    if (this.isNotCompleted()) {
      throw PaymentException.of(PaymentErrorCode.CANNOT_UPDATE_OUTBOX_EVENT, this.getId());
    }

    this.outboxEvent = event;

    // check after linking
    checkValidOutboxEvent();
  }

  public Long getOutboxEventId() {
    return this.outboxEvent.getId();
  }

  public OutboxEvent getOutboxEvent() {
    return this.outboxEvent.copy();
  }

  public void updateFromPaymentRequest(PaymentRequest paymentRequest, PaymentMethod paymentMethod) {
    checkPersisted();

    if (this.isNotUpdatable()) {
      return;
    }

    // if the payment method is not point type, check the persistence state.
    if (paymentMethod.isNotPointType()) {
      paymentMethod.checkPersisted();
    }

    this.amounts = paymentRequest.getAmounts();
    this.payMethodId = paymentRequest.getPayMethodId();
    this.payMethodType = paymentMethod.getMethodType();
    this.extPayProvider = paymentMethod.getExtPayProviderType();
  }

  public void ready() {
    checkPersisted();

    if (this.status != PaymentStatus.INIT) {
      throw PaymentException.of(PaymentErrorCode.CANNOT_UPDATE_STATUS, this.getId());
    }

    this.status = PaymentStatus.READY;
  }

  public void markPgCompletedAt(ZonedDateTime pgCompletedAt) {
    checkPersisted();

    this.payCompletedAt = pgCompletedAt;
  }

  public ZonedDateTime resolvePayCompletedAt(ZonedDateTime defaultTime) {
    if (this.payCompletedAt != null) {
      return this.payCompletedAt;
    }

    if (this.transactions != null
        && this.transactions.isNotEmpty()
        && this.transactions.getPgCompletedAtOrNull() != null) {
      return this.transactions.getPgCompletedAtOrNull();
    }

    if (defaultTime != null) {
      return defaultTime;
    }

    throw new IllegalStateException(
        "pgCompletedAt is not available for payment (id: " + this.getId() + ")");
  }

  public boolean canUpdateExistingPgPayTransaction(PaymentTransaction transaction) {
    if (transaction.isNotPgPay()) {
      return false;
    }

    return this.isUpdatable()
        && Objects.equals(
            this.payMethodId, transaction.getPayMethodId()) // includes null comparison
        && this.payMethodType == transaction.getPayMethodType()
        && this.extPayProvider == transaction.getExtPayProvider()
        && this.getPayAmount().equals(transaction.getAmount());
  }
}
