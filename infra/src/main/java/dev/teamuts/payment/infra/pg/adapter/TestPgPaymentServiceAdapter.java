package dev.teamuts.payment.infra.pg.adapter;

import dev.teamuts.payment.domain.payment.constant.PaymentTransactionStatus;
import dev.teamuts.payment.domain.payment.model.PaymentMethod;
import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.model.ExtPgPaymentTransaction;
import dev.teamuts.payment.domain.pg.model.PgAccount;
import dev.teamuts.payment.domain.pg.port.infra.ExternalPgPaymentServicePort;
import dev.teamuts.payment.infra.pg.constant.TestPgOperationType;
import dev.teamuts.shared.config.AppProfile;
import dev.teamuts.shared.domain.annotation.InfraAdapter;
import java.util.UUID;
import org.springframework.context.annotation.Profile;

/** only for local test. */
@InfraAdapter
@Profile(AppProfile.LOCAL)
public class TestPgPaymentServiceAdapter implements ExternalPgPaymentServicePort {
  private static final String TEST_PG_TRANSACTION_ID_PREFIX = "TEST_PG_";

  @Override
  public ExtPgPaymentTransaction retrievePgPaymentTransaction(PaymentTransaction transaction) {
    return ExtPgPaymentTransaction.fromPgTest(
        transaction,
        transaction.getExtPayTransactionId(),
        transaction.getExtResponseCode(),
        transaction.getExtErrorCode(),
        transaction.getExtErrorMessage(),
        TestPgOperationType.RETRIEVE_PAYMENT_TRANSACTION,
        PaymentTransactionStatus.READY);
  }

  @Override
  public ExtPgPaymentTransaction createPgTransaction(
      PaymentTransaction transaction, PgAccount pgAccount, PaymentMethod paymentMethod) {
    return ExtPgPaymentTransaction.fromPgTest(
        transaction,
        TEST_PG_TRANSACTION_ID_PREFIX + UUID.randomUUID(),
        "200",
        null,
        null,
        TestPgOperationType.CREATE_PAYMENT_TRANSACTION,
        PaymentTransactionStatus.READY);
  }

  @Override
  public ExtPgPaymentTransaction confirmPgTransaction(PaymentTransaction transaction) {
    return ExtPgPaymentTransaction.fromPgTest(
        transaction,
        TEST_PG_TRANSACTION_ID_PREFIX + UUID.randomUUID(),
        "200",
        null,
        null,
        TestPgOperationType.CONFIRM_PAYMENT_TRANSACTION,
        PaymentTransactionStatus.COMPLETED);
  }

  @Override
  public boolean supports(ExternalPayProviderType key) {
    return ExternalPayProviderType.TEST == key;
  }
}
