package dev.teamuts.payment.domain.pg.model.sub;

import dev.teamuts.payment.domain.common.external.ExtPaymentTransaction;
import dev.teamuts.payment.domain.payment.constant.PaymentTransactionStatus;
import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import dev.teamuts.payment.domain.pg.constant.ExtOperationResultStatus;
import java.util.Objects;
import lombok.Builder;
import lombok.Getter;

/** External Payment Gateway Payment Transaction */
@Getter
public class ExtPgPaymentTransaction extends ExtPaymentTransaction {
  @Builder(access = lombok.AccessLevel.PRIVATE)
  public ExtPgPaymentTransaction(
      Long payTransactionId,
      String pgTransactionId,
      String pgResponseCode,
      String pgErrCode,
      String pgErrMessage,
      String pgOperationName,
      ExtOperationResultStatus resultStatus,
      PaymentTransactionStatus domainStatus) {
    super(
        payTransactionId,
        pgTransactionId,
        resultStatus,
        domainStatus,
        pgResponseCode,
        pgErrCode,
        pgErrMessage,
        pgOperationName);
  }

  public static ExtPgPaymentTransaction fromPg(
      PaymentTransaction transaction,
      String pgTransactionId,
      String pgResponseCode,
      String errCode,
      String errMsg,
      String pgOperationName,
      PaymentTransactionStatus domainStatus) {

    checkPgTransactionIdConsistency(transaction, pgTransactionId);

    return ExtPgPaymentTransaction.builder()
        .payTransactionId(transaction.getId())
        .pgTransactionId(pgTransactionId)
        .pgResponseCode(pgResponseCode)
        .pgErrCode(errCode)
        .pgErrMessage(errMsg)
        .pgOperationName(pgOperationName)
        .resultStatus(ExtOperationResultStatus.SUCCEEDED)
        .domainStatus(domainStatus)
        .build();
  }

  public static ExtPgPaymentTransaction fromPgTest(
      PaymentTransaction transaction,
      String pgTransactionId,
      String pgResponseCode,
      String errCode,
      String errMsg,
      String pgOperationName,
      PaymentTransactionStatus domainStatus) {

    return ExtPgPaymentTransaction.builder()
        .payTransactionId(transaction.getId())
        .pgTransactionId(pgTransactionId)
        .pgResponseCode(pgResponseCode)
        .pgErrCode(errCode)
        .pgErrMessage(errMsg)
        .pgOperationName(pgOperationName)
        .resultStatus(ExtOperationResultStatus.SUCCEEDED)
        .domainStatus(domainStatus)
        .build();
  }

  public static ExtPgPaymentTransaction invalidRequest(
      PaymentTransaction transaction,
      String pgResponseCode,
      String errCode,
      String errMsg,
      String pgOperationName) {
    return ExtPgPaymentTransaction.builder()
        .payTransactionId(transaction.getId())
        .pgTransactionId(transaction.getPgTransactionId())
        .pgResponseCode(pgResponseCode)
        .pgErrCode(errCode)
        .pgErrMessage(errMsg)
        .pgOperationName(pgOperationName)
        .resultStatus(ExtOperationResultStatus.INVALID_REQUEST)
        .domainStatus(PaymentTransactionStatus.FAILED)
        .build();
  }

  public static ExtPgPaymentTransaction apiFailed(
      PaymentTransaction transaction,
      String pgResponseCode,
      String errCode,
      String errMsg,
      String pgOperationName) {
    return ExtPgPaymentTransaction.builder()
        .payTransactionId(transaction.getId())
        .pgTransactionId(transaction.getPgTransactionId())
        .pgResponseCode(pgResponseCode)
        .pgErrCode(errCode)
        .pgErrMessage(errMsg)
        .pgOperationName(pgOperationName)
        .resultStatus(ExtOperationResultStatus.FAILED)
        .domainStatus(PaymentTransactionStatus.FAILED)
        .build();
  }

  public static ExtPgPaymentTransaction timeout(
      PaymentTransaction transaction,
      String pgResponseCode,
      String errCode,
      String errMsg,
      String pgOperationName) {
    return ExtPgPaymentTransaction.builder()
        .payTransactionId(transaction.getId())
        .pgTransactionId(transaction.getPgTransactionId())
        .pgResponseCode(pgResponseCode)
        .pgErrCode(errCode)
        .pgErrMessage(errMsg)
        .pgOperationName(pgOperationName)
        .resultStatus(ExtOperationResultStatus.TIMEOUT)
        .domainStatus(PaymentTransactionStatus.PENDING)
        .build();
  }

  /**
   * if the tx has pgTransactionId, it must match the provided pgTransactionId there is a case where
   * the transaction is not associated with pgTransactionId yet.
   */
  private static void checkPgTransactionIdConsistency(
      PaymentTransaction transaction, String pgTransactionId) {
    if (transaction.getPgTransactionId() != null
        && !Objects.equals(transaction.getPgTransactionId(), pgTransactionId)) {
      throw new IllegalArgumentException(
          "PG transaction ID does not match (txId: %d, pgTxId: %s)"
              .formatted(transaction.getId(), pgTransactionId));
    }
  }
}
