package dev.teamuts.payment.domain.payment.model;

import static dev.teamuts.payment.domain.payment.constant.PaymentTransactionStatus.INIT;
import static dev.teamuts.payment.domain.payment.constant.PaymentTransactionStatus.READY;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.teamuts.payment.domain.order.constant.AppServiceType;
import dev.teamuts.payment.domain.payment.constant.PaySequenceType;
import dev.teamuts.payment.domain.payment.constant.PaymentMethodType;
import dev.teamuts.payment.domain.payment.constant.PaymentStatus;
import dev.teamuts.payment.domain.payment.constant.PaymentTransactionStatus;
import dev.teamuts.payment.domain.payment.constant.PaymentType;
import dev.teamuts.payment.domain.payment.error.PaymentException;
import dev.teamuts.payment.domain.payment.error.PaymentTransactionErrorCode;
import dev.teamuts.payment.domain.pg.constant.ExtOperationResultStatus;
import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.shared.domain.constant.Currency;
import dev.teamuts.shared.domain.constant.ModelSourceType;
import dev.teamuts.shared.domain.model.Money;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class PaymentTransactionTest {
  private static Payment payment(int pay, int points) {
    return Payment.fromDatabase(
        1L,
        2L,
        "taxi-123",
        3L,
        AppServiceType.TAXI,
        PaymentType.TAXI_FARE,
        PaymentStatus.INIT,
        ExternalPayProviderType.STRIPE,
        null,
        BigDecimal.valueOf(pay),
        BigDecimal.valueOf(points),
        Currency.AUD,
        4L,
        PaymentMethodType.CARD);
  }

  private static PaymentTransaction stored(
      PaymentTransactionStatus status, String pgId, ZonedDateTime completedAt) {
    return PaymentTransaction.fromDatabase(
        5L,
        3L,
        1L,
        2L,
        "taxi-123",
        4L,
        PaymentMethodType.CARD,
        AppServiceType.TAXI,
        PaymentType.TAXI_FARE,
        BigDecimal.TEN,
        Currency.AUD,
        ExternalPayProviderType.STRIPE,
        pgId,
        "response",
        "code",
        "message",
        completedAt,
        completedAt,
        "detail",
        status,
        PaySequenceType.PG_PAY);
  }

  @Test
  void initPayCopiesPaymentAndStartsWithoutPgAssociation() {
    Payment payment = payment(10, 5);
    PaymentTransaction tx = PaymentTransaction.initPay(payment);
    assertInitialTransaction(tx);
    assertThat(tx.getPayMethodId()).isEqualTo(4L);
    assertThat(tx.getPayMethodType()).isEqualTo(PaymentMethodType.CARD);
    assertThat(tx.getExtPayProvider()).isEqualTo(ExternalPayProviderType.STRIPE);
    assertThat(tx.getAmount()).isEqualTo(payment.getPayAmount());
    assertThat(tx.getSequenceType()).isEqualTo(PaySequenceType.PG_PAY);
    assertThat(tx.isPgPay()).isTrue();
    assertThat(tx.isNotPgPay()).isFalse();
    assertThat(tx.isNotPointPay()).isTrue();
    assertThat(tx.needsPgAssociation()).isTrue();
    assertThat(tx.isAlreadyAssociatedWithPg()).isFalse();
  }

  @Test
  void initPointConvertsPointsAndOmitsCardDetails() {
    Payment payment = payment(10, 5);
    PaymentTransaction tx = PaymentTransaction.initPoint(payment);
    assertInitialTransaction(tx);
    assertThat(tx.getPayMethodId()).isNull();
    assertThat(tx.getPayMethodType()).isEqualTo(PaymentMethodType.POINT);
    assertThat(tx.getExtPayProvider()).isEqualTo(ExternalPayProviderType.NONE);
    assertThat(tx.getAmount()).isEqualTo(Money.fromPoint(payment.getPointAmount()));
    assertThat(tx.getSequenceType()).isEqualTo(PaySequenceType.POINT);
    assertThat(tx.isPgPay()).isFalse();
    assertThat(tx.isNotPgPay()).isTrue();
    assertThat(tx.isNotPointPay()).isFalse();
  }

  private static void assertInitialTransaction(PaymentTransaction tx) {
    assertThat(tx.getSourceType()).isEqualTo(ModelSourceType.LOGIC);
    assertThat(tx.getPaymentId()).isEqualTo(1L);
    assertThat(tx.getOrderId()).isEqualTo(2L);
    assertThat(tx.getMemberId()).isEqualTo(3L);
    assertThat(tx.getServiceType()).isEqualTo(AppServiceType.TAXI);
    assertThat(tx.getPaymentType()).isEqualTo(PaymentType.TAXI_FARE);
    assertThat(tx.getStatus()).isEqualTo(INIT);
    assertThat(tx.canBeConfirmed()).isFalse();
  }

  @Test
  void initPayRejectsZeroPayAmount() {
    PaymentException error =
        assertThrows(PaymentException.class, () -> PaymentTransaction.initPay(payment(0, 5)));
    assertThat(error.getErrorCode())
        .isEqualTo(PaymentTransactionErrorCode.CANNOT_GENERATE_WITH_NO_PAY_AMOUNT);
  }

  @Test
  void initPointRejectsZeroPointAmount() {
    PaymentException error =
        assertThrows(PaymentException.class, () -> PaymentTransaction.initPoint(payment(10, 0)));
    assertThat(error.getErrorCode())
        .isEqualTo(PaymentTransactionErrorCode.CANNOT_GENERATE_WITH_NO_POINT_AMOUNT);
  }

  @Test
  void fromDatabaseRestoresIdentifiersAmountAndPgDetails() {
    ZonedDateTime time = ZonedDateTime.parse("2026-01-15T03:04:05Z");
    PaymentTransaction tx = stored(PaymentTransactionStatus.COMPLETED, "pg", time);
    assertThat(tx.getId()).isEqualTo(5L);
    assertThat(tx.getSourceType()).isEqualTo(ModelSourceType.DATABASE);
    assertThat(tx.getAmount()).isEqualTo(Money.of(BigDecimal.TEN, Currency.AUD));
    assertThat(tx.getSequenceType()).isEqualTo(PaySequenceType.PG_PAY);
    assertThat(tx.getExtPayTransactionId()).isEqualTo("pg");
    assertThat(tx.getPayCompletedAt()).isEqualTo(time);
    assertThat(tx.getExtResponseCode()).isEqualTo("response");
    assertThat(tx.getExtErrorCode()).isEqualTo("code");
    assertThat(tx.getExtErrorMessage()).isEqualTo("message");
    assertThat(tx.getDetailMessage()).isEqualTo("detail");
    assertThat(tx.notMarkedCompleted()).isFalse();
  }

  @Test
  void readyEnablesConfirmation() {
    PaymentTransaction tx = PaymentTransaction.initPay(payment(10, 0));
    tx.ready();
    assertThat(tx.getStatus()).isEqualTo(READY);
    assertThat(tx.canBeConfirmed()).isTrue();
    assertThat(tx.needsPgAssociation()).isFalse();
  }

  @ParameterizedTest
  @EnumSource(mode = EnumSource.Mode.EXCLUDE, names = "INIT")
  void nonInitialTransactionsRejectReadyAndIgnorePaymentChanges(PaymentTransactionStatus status) {
    PaymentTransaction tx = stored(status, "pg", null);
    PaymentException error = assertThrows(PaymentException.class, tx::ready);
    assertThat(error.getErrorCode()).isEqualTo(PaymentTransactionErrorCode.CANNOT_BE_READY);
    tx.updateWithPayment(payment(0, 5));
    assertThat(tx.getStatus()).isEqualTo(status);
    assertThat(tx.getExtPayTransactionId()).isEqualTo("pg");
    assertThat(tx.getAmount()).isEqualTo(Money.of(BigDecimal.TEN, Currency.AUD));
  }

  @ParameterizedTest
  @EnumSource
  void processingAndAssociationDependOnStatus(PaymentTransactionStatus status) {
    PaymentTransaction pg = stored(status, "pg", null);
    PaymentTransaction point =
        PaymentTransaction.fromDatabase(
            6L,
            3L,
            1L,
            2L,
            "taxi-123",
            null,
            PaymentMethodType.POINT,
            AppServiceType.TAXI,
            PaymentType.TAXI_FARE,
            BigDecimal.ONE,
            Currency.AUD,
            ExternalPayProviderType.NONE,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            status,
            PaySequenceType.POINT);

    boolean blocked = status != INIT && status != READY;

    assertThat(pg.cannotContinueProcessingPay()).isEqualTo(blocked);
    assertThat(point.cannotContinueProcessingPay()).isEqualTo(blocked);
    assertThat(pg.canBeConfirmed()).isEqualTo(status == READY);
    assertThat(pg.needsPgAssociation()).isFalse();
    assertThat(pg.isAlreadyAssociatedWithPg())
        .isEqualTo(
            switch (status) {
              case COMPLETED, CANCELED, DISCARDED -> false;
              default -> true;
            });
    assertThat(pg.notMarkedCompleted()).isTrue();
  }

  @Test
  void completedExternalResultRecordsCompletionTime() {
    PaymentTransaction tx = stored(READY, "pg", null);
    tx.updateExtTransactionInfo(
        new ExtPaymentTransaction(
            5L,
            "confirmed",
            ExtOperationResultStatus.SUCCEEDED,
            PaymentTransactionStatus.COMPLETED,
            "ok",
            null,
            null,
            () -> "CONFIRM") {});
    assertThat(tx.getExtPayTransactionId()).isEqualTo("confirmed");
    assertThat(tx.getExtResponseCode()).isEqualTo("ok");
    assertThat(tx.getExtErrorCode()).isNull();
    assertThat(tx.getExtErrorMessage()).isNull();
    assertThat(tx.getDetailMessage()).isEqualTo("CONFIRM");
    assertThat(tx.getStatus()).isEqualTo(PaymentTransactionStatus.COMPLETED);
    assertThat(tx.getPayCompletedAt()).isNotNull();
    assertThat(tx.notMarkedCompleted()).isFalse();
  }

  @Test
  void failedExternalResultTruncatesFieldsWithoutMarkingCompletion() {
    PaymentTransaction tx = stored(READY, "pg", null);
    tx.updateExtTransactionInfo(
        new ExtPaymentTransaction(
            5L,
            "pg",
            ExtOperationResultStatus.FAILED,
            PaymentTransactionStatus.FAILED,
            "r".repeat(256),
            "c".repeat(256),
            "m".repeat(256),
            () -> "d".repeat(256)) {});
    assertThat(tx.getStatus()).isEqualTo(PaymentTransactionStatus.FAILED);
    assertThat(tx.getPayCompletedAt()).isNull();
    assertThat(tx.getExtResponseCode()).isEqualTo("r".repeat(255));
    assertThat(tx.getExtErrorCode()).isEqualTo("c".repeat(255));
    assertThat(tx.getExtErrorMessage()).isEqualTo("m".repeat(255));
    assertThat(tx.getDetailMessage()).isEqualTo("d".repeat(255));
  }

  @Test
  void applicationExceptionRecordsBoundedDetailWithoutChangingStatus() {
    PaymentTransaction tx = stored(READY, "pg", null);
    tx.updateWithAppException(new IllegalStateException("x".repeat(300)));
    assertThat(tx.getDetailMessage())
        .isEqualTo(("[IllegalStateException] " + "x".repeat(300)).substring(0, 255));
    assertThat(tx.getStatus()).isEqualTo(READY);
  }

  @Test
  void matchingPaymentClearsInitialPgAssociation() {
    PaymentTransaction tx = stored(INIT, "pg", null);
    tx.updateWithPayment(payment(10, 5));
    assertThat(tx.getExtPayTransactionId()).isNull();
    assertThat(tx.needsPgAssociation()).isTrue();
  }

  @Test
  void changedAmountsRefreshBothTransactionsAndKeepPgId() {
    PaymentTransaction pg = stored(INIT, "pg", null);
    PaymentTransaction point = PaymentTransaction.initPoint(payment(10, 5));
    Payment updated = payment(12, 3);
    pg.updateWithPayment(updated);
    point.updateWithPayment(updated);
    assertThat(pg.getAmount()).isEqualTo(updated.getPayAmount());
    assertThat(pg.getExtPayTransactionId()).isEqualTo("pg");
    assertThat(point.getAmount()).isEqualTo(Money.fromPoint(updated.getPointAmount()));
  }

  @Test
  void removingAnAmountDiscardsItsInitialTransaction() {
    Payment payment = payment(10, 5);
    PaymentTransaction pg = PaymentTransaction.initPay(payment);
    PaymentTransaction point = PaymentTransaction.initPoint(payment);
    pg.updateWithPayment(payment(0, 15));
    point.updateWithPayment(payment(15, 0));
    assertThat(pg.getStatus()).isEqualTo(PaymentTransactionStatus.DISCARDED);
    assertThat(point.getStatus()).isEqualTo(PaymentTransactionStatus.DISCARDED);
  }
}
