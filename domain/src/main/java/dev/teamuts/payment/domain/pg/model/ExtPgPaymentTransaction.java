package dev.teamuts.payment.domain.pg.model;

import dev.teamuts.payment.domain.payment.constant.ExtOperationType;
import dev.teamuts.payment.domain.payment.constant.PaymentTransactionStatus;
import dev.teamuts.payment.domain.payment.model.ExtPaymentTransaction;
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
      ExtOperationType pgOperation,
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
        pgOperation);
  }

  public static ExtPgPaymentTransaction fromPg(
      PaymentTransaction transaction,
      String pgTransactionId,
      String pgResponseCode,
      String errCode,
      String errMsg,
      ExtOperationType pgOperation,
      PaymentTransactionStatus domainStatus) {

    checkPgTransactionIdConsistency(transaction, pgTransactionId);

    return ExtPgPaymentTransaction.builder()
        .payTransactionId(transaction.getId())
        .pgTransactionId(pgTransactionId)
        .pgResponseCode(pgResponseCode)
        .pgErrCode(errCode)
        .pgErrMessage(errMsg)
        .pgOperation(pgOperation)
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
      ExtOperationType pgOperation,
      PaymentTransactionStatus domainStatus) {
    return ExtPgPaymentTransaction.builder()
        .payTransactionId(transaction.getId())
        .pgTransactionId(pgTransactionId)
        .pgResponseCode(pgResponseCode)
        .pgErrCode(errCode)
        .pgErrMessage(errMsg)
        .pgOperation(pgOperation)
        .resultStatus(ExtOperationResultStatus.SUCCEEDED)
        .domainStatus(domainStatus)
        .build();
  }

  public static ExtPgPaymentTransaction invalidRequest(
      PaymentTransaction transaction,
      String pgResponseCode,
      String errCode,
      String errMsg,
      ExtOperationType pgOperation) {
    return ExtPgPaymentTransaction.builder()
        .payTransactionId(transaction.getId())
        .pgTransactionId(transaction.getExtPayTransactionId())
        .pgResponseCode(pgResponseCode)
        .pgErrCode(errCode)
        .pgErrMessage(errMsg)
        .pgOperation(pgOperation)
        .resultStatus(ExtOperationResultStatus.INVALID_REQUEST)
        .domainStatus(PaymentTransactionStatus.FAILED)
        .build();
  }

  public static ExtPgPaymentTransaction apiFailed(
      PaymentTransaction transaction,
      String pgResponseCode,
      String errCode,
      String errMsg,
      ExtOperationType pgOperation) {
    return ExtPgPaymentTransaction.builder()
        .payTransactionId(transaction.getId())
        .pgTransactionId(transaction.getExtPayTransactionId())
        .pgResponseCode(pgResponseCode)
        .pgErrCode(errCode)
        .pgErrMessage(errMsg)
        .pgOperation(pgOperation)
        .resultStatus(ExtOperationResultStatus.FAILED)
        .domainStatus(PaymentTransactionStatus.FAILED)
        .build();
  }

  public static ExtPgPaymentTransaction timeout(
      PaymentTransaction transaction,
      String pgResponseCode,
      String errCode,
      String errMsg,
      ExtOperationType pgOperation) {
    return ExtPgPaymentTransaction.builder()
        .payTransactionId(transaction.getId())
        .pgTransactionId(transaction.getExtPayTransactionId())
        .pgResponseCode(pgResponseCode)
        .pgErrCode(errCode)
        .pgErrMessage(errMsg)
        .pgOperation(pgOperation)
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
    if (transaction.getExtPayTransactionId() != null
        && !Objects.equals(transaction.getExtPayTransactionId(), pgTransactionId)) {
      throw new IllegalArgumentException(
          "PG transaction ID does not match (txId: %d, pgTxId: %s)"
              .formatted(transaction.getId(), pgTransactionId));
    }
  }
}
