package dev.teamuts.payment.domain.payment.model;

import dev.teamuts.payment.domain.order.constant.AppServiceType;
import dev.teamuts.payment.domain.payment.constant.PaySequenceType;
import dev.teamuts.payment.domain.payment.constant.PaymentMethodType;
import dev.teamuts.payment.domain.payment.constant.PaymentTransactionStatus;
import dev.teamuts.payment.domain.payment.constant.PaymentType;
import dev.teamuts.payment.domain.payment.error.PaymentException;
import dev.teamuts.payment.domain.payment.error.PaymentTransactionErrorCode;
import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.shared.domain.annotation.DomainModel;
import dev.teamuts.shared.domain.constant.Currency;
import dev.teamuts.shared.domain.constant.ModelSourceType;
import dev.teamuts.shared.domain.model.BaseIdentifiableModel;
import dev.teamuts.shared.domain.model.Money;
import dev.teamuts.shared.utils.AppTimeUtils;
import dev.teamuts.shared.utils.StringUtils;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.Delegate;
import org.jspecify.annotations.Nullable;

@DomainModel
@Getter
public class PaymentTransaction extends BaseIdentifiableModel<Long> {
  private final Long memberId;
  private final Long paymentId;
  private final Long orderId;
  private final String extOrderNum;
  @Nullable private Long payMethodId;
  private PaymentMethodType payMethodType;
  private final AppServiceType serviceType;
  private final PaymentType paymentType;
  private Money amount;
  private ExternalPayProviderType extPayProvider;
  private String extPayTransactionId;
  private String extResponseCode;
  private String extErrorCode;
  private String extErrorMessage;
  @Nullable private ZonedDateTime payCompletedAt;
  @Nullable private ZonedDateTime pgReconciledAt;
  private String detailMessage;
  @Delegate private PaymentTransactionStatus status;
  private final PaySequenceType sequenceType;

  public static final int MAX_RESPONSE_CODE_LENGTH = 255;
  public static final int MAX_ERROR_CODE_LENGTH = 255;
  public static final int MAX_ERROR_MSG_LENGTH = 255;
  public static final int MAX_DETAIL_MSG_LENGTH = 255;

  @Builder(access = AccessLevel.PRIVATE, toBuilder = true)
  private PaymentTransaction(
      @Builder.ObtainVia(method = "getId") Long id,
      @Builder.ObtainVia(method = "getSourceType") ModelSourceType sourceType,
      Long memberId,
      Long paymentId,
      Long orderId,
      String extOrderNum,
      @Nullable Long payMethodId,
      PaymentMethodType payMethodType,
      AppServiceType serviceType,
      PaymentType paymentType,
      Money amount,
      ExternalPayProviderType extPayProvider,
      String extPayTransactionId,
      String extResponseCode,
      String extErrorCode,
      String extErrorMessage,
      @Nullable ZonedDateTime payCompletedAt,
      @Nullable ZonedDateTime pgReconciledAt,
      String detailMessage,
      PaymentTransactionStatus status,
      PaySequenceType sequenceType) {
    super(id, sourceType);
    this.memberId = memberId;
    this.paymentId = paymentId;
    this.orderId = orderId;
    this.extOrderNum = extOrderNum;
    this.payMethodId = payMethodId;
    this.payMethodType = payMethodType;
    this.serviceType = serviceType;
    this.paymentType = paymentType;
    this.amount = amount;
    this.extPayProvider = extPayProvider;
    this.extPayTransactionId = extPayTransactionId;
    this.extResponseCode = extResponseCode;
    this.extErrorCode = extErrorCode;
    this.extErrorMessage = extErrorMessage;
    this.payCompletedAt = payCompletedAt;
    this.pgReconciledAt = pgReconciledAt;
    this.detailMessage = detailMessage;
    this.status = status;
    this.sequenceType = sequenceType;
  }

  public static PaymentTransaction initPay(Payment payment) {
    if (payment.hasNoPayAmount()) {
      throw PaymentException.of(
          PaymentTransactionErrorCode.CANNOT_GENERATE_WITH_NO_PAY_AMOUNT, payment.getId());
    }

    return PaymentTransaction.builder()
        .sourceType(ModelSourceType.LOGIC)
        .memberId(payment.getMemberId())
        .paymentId(payment.getId())
        .orderId(payment.getOrderId())
        .extOrderNum(payment.getExtOrderNum())
        .payMethodId(payment.getPayMethodId())
        .payMethodType(payment.getPayMethodType())
        .serviceType(payment.getServiceType())
        .paymentType(payment.getPaymentType())
        .amount(payment.getPayAmount())
        .extPayProvider(payment.getExtPayProvider())
        .status(PaymentTransactionStatus.INIT)
        .sequenceType(PaySequenceType.PG_PAY)
        .build();
  }

  public static PaymentTransaction initPoint(Payment payment) {
    if (payment.hasNoPointAmount()) {
      throw PaymentException.of(
          PaymentTransactionErrorCode.CANNOT_GENERATE_WITH_NO_POINT_AMOUNT, payment.getId());
    }

    return PaymentTransaction.builder()
        .sourceType(ModelSourceType.LOGIC)
        .memberId(payment.getMemberId())
        .paymentId(payment.getId())
        .orderId(payment.getOrderId())
        .extOrderNum(payment.getExtOrderNum())
        .payMethodId(null) // POINT > payMethodId = null
        .payMethodType(PaymentMethodType.POINT)
        .serviceType(payment.getServiceType())
        .paymentType(payment.getPaymentType())
        .amount(Money.fromPoint(payment.getPointAmount()))
        .extPayProvider(ExternalPayProviderType.NONE)
        .status(PaymentTransactionStatus.INIT)
        .sequenceType(PaySequenceType.POINT)
        .build();
  }

  public static PaymentTransaction fromDatabase(
      Long id,
      Long memberId,
      Long paymentId,
      Long orderId,
      String extOrderNum,
      Long payMethodId,
      PaymentMethodType payMethodType,
      AppServiceType serviceType,
      PaymentType paymentType,
      BigDecimal amount,
      Currency currency,
      ExternalPayProviderType extPayProvider,
      String extPayTransactionId,
      String extResponseCode,
      String extErrorCode,
      String extErrorMessage,
      ZonedDateTime payCompletedAt,
      ZonedDateTime pgReconciledAt,
      String detailMessage,
      PaymentTransactionStatus status,
      PaySequenceType sequenceType) {
    return PaymentTransaction.builder()
        .id(id)
        .sourceType(ModelSourceType.DATABASE)
        .memberId(memberId)
        .paymentId(paymentId)
        .orderId(orderId)
        .extOrderNum(extOrderNum)
        .payMethodId(payMethodId)
        .payMethodType(payMethodType)
        .serviceType(serviceType)
        .paymentType(paymentType)
        .amount(Money.of(amount, currency))
        .extPayProvider(extPayProvider)
        .extPayTransactionId(extPayTransactionId)
        .extResponseCode(extResponseCode)
        .extErrorCode(extErrorCode)
        .extErrorMessage(extErrorMessage)
        .payCompletedAt(payCompletedAt)
        .pgReconciledAt(pgReconciledAt)
        .detailMessage(detailMessage)
        .status(status)
        .sequenceType(sequenceType)
        .build();
  }

  public void updateExtTransactionInfo(ExtPaymentTransaction extTransaction) {
    this.extPayTransactionId = extTransaction.getExtTransactionId();
    this.extResponseCode =
        StringUtils.truncate(extTransaction.getExtResponseCode(), MAX_RESPONSE_CODE_LENGTH);
    this.extErrorCode = StringUtils.truncate(extTransaction.getExtErrCode(), MAX_ERROR_CODE_LENGTH);
    this.extErrorMessage =
        StringUtils.truncate(extTransaction.getExtErrMessage(), MAX_ERROR_MSG_LENGTH);
    this.detailMessage =
        StringUtils.truncate(extTransaction.getExtOperation().name(), MAX_DETAIL_MSG_LENGTH);

    this.status = extTransaction.getDomainStatus();

    // only when the transaction is completed
    if (isCompleted()) {
      this.payCompletedAt = AppTimeUtils.getNowTime();
    }
  }

  public void updateWithAppException(Exception e) {
    this.detailMessage =
        StringUtils.truncate(
            "[%s] %s".formatted(e.getClass().getSimpleName(), e.getMessage()),
            MAX_DETAIL_MSG_LENGTH);
  }

  public boolean cannotContinueProcessingPay() {
    if (this.payMethodType.isRequirePg()) {
      return !PaymentTransactionStatus.PG_PAY_PROCESSABLE_STATUSES.contains(this.status);
    }

    if (this.payMethodType == PaymentMethodType.POINT) {
      return !PaymentTransactionStatus.POINT_PAY_PROCESSABLE_STATUSES.contains(this.status);
    }

    return false;
  }

  public boolean needsPgAssociation() {
    return isInit() && this.extPayTransactionId == null;
  }

  public boolean isAlreadyAssociatedWithPg() {
    return isNotFinalized() && this.extPayTransactionId != null;
  }

  public boolean canBeConfirmed() {
    return isReady();
  }

  public boolean isNotPointPay() {
    return this.payMethodType != PaymentMethodType.POINT
        || this.sequenceType != PaySequenceType.POINT;
  }

  public boolean isPgPay() {
    return this.payMethodType.isRequirePg() && this.sequenceType == PaySequenceType.PG_PAY;
  }

  public boolean isNotPgPay() {
    return !isPgPay();
  }

  public void ready() {
    if (isNotInit()) {
      throw PaymentException.of(PaymentTransactionErrorCode.CANNOT_BE_READY, this.getId());
    }

    this.status = PaymentTransactionStatus.READY;
  }

  public boolean notMarkedCompleted() {
    return isNotCompleted() || this.payCompletedAt == null;
  }

  public void updateWithPayment(Payment payment) {
    // it has its own status which can be reconciled.
    if (this.status.isNotUpdatable()) {
      return;
    }

    // if this tx is not applicable to the payment, discard it.
    if (this.sequenceType.isNotApplicableTo(payment)) {
      this.status = PaymentTransactionStatus.DISCARDED;
      return;
    }

    // assign the payment info to the transaction based on the sequence type
    switch (this.sequenceType) {
      case PG_PAY -> {
        // if the transaction should be updated, reset the extPayTransactionId to null.
        if (payment.canUpdateExistingPgPayTransaction(this)) {
          // pgTransactionId can be updated if only the transaction status is INIT
          // because it could be confirmed after REDAY status.
          this.extPayTransactionId = null;
        }

        this.payMethodId = payment.getPayMethodId();
        this.payMethodType = payment.getPayMethodType();
        this.extPayProvider = payment.getExtPayProvider();
        this.amount = payment.getPayAmount();
      }
      case POINT -> {
        this.amount = Money.fromPoint(payment.getPointAmount());
      }
    }
  }
}
