package dev.teamuts.payment.domain.point.model;

import dev.teamuts.payment.domain.payment.constant.ExtOperationType;
import dev.teamuts.payment.domain.payment.constant.PaymentTransactionStatus;
import dev.teamuts.payment.domain.payment.model.ExtPaymentTransaction;
import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import dev.teamuts.payment.domain.pg.constant.ExtOperationResultStatus;
import lombok.Builder;
import lombok.Getter;

@Getter
public class ExtPointPaymentTransaction extends ExtPaymentTransaction {
  @Builder(access = lombok.AccessLevel.PRIVATE)
  private ExtPointPaymentTransaction(
      Long payTransactionId,
      String pointTransactionId,
      ExtOperationResultStatus resultStatus,
      PaymentTransactionStatus domainStatus,
      String pointResponseCode,
      String pointErrCode,
      String pointErrMessage,
      ExtOperationType pointOperation) {
    super(
        payTransactionId,
        pointTransactionId,
        resultStatus,
        domainStatus,
        pointResponseCode,
        pointErrCode,
        pointErrMessage,
        pointOperation);
  }

  public static ExtPointPaymentTransaction fromPointWithResultOk(
      PaymentTransaction transaction,
      String pointTransactionId,
      String pointResponseCode,
      String pointErrCode,
      String pointErrMessage,
      ExtOperationType pointOperation,
      PaymentTransactionStatus domainStatus) {
    return ExtPointPaymentTransaction.builder()
        .payTransactionId(transaction.getId())
        .pointTransactionId(pointTransactionId)
        .resultStatus(ExtOperationResultStatus.SUCCEEDED)
        .domainStatus(domainStatus)
        .pointResponseCode(pointResponseCode)
        .pointErrCode(pointErrCode)
        .pointErrMessage(pointErrMessage)
        .pointOperation(pointOperation)
        .build();
  }

  public static ExtPointPaymentTransaction fromPointNotFound(
      PaymentTransaction transaction, ExtOperationType pointOperation) {
    // If the pay transaction was pending and the point transaction was not found,
    // then it should be requested again.
    return ExtPointPaymentTransaction.builder()
        .payTransactionId(transaction.getId())
        .pointTransactionId(transaction.getExtPayTransactionId())
        .resultStatus(ExtOperationResultStatus.INVALID_REQUEST)
        .domainStatus(
            transaction.isPending() ? PaymentTransactionStatus.READY : transaction.getStatus())
        .pointResponseCode(null)
        .pointErrCode(null)
        .pointErrMessage(null)
        .pointOperation(pointOperation)
        .build();
  }

  public static ExtPointPaymentTransaction apiFailed(
      PaymentTransaction transaction,
      ExtOperationType operationType,
      String responseCode,
      String errCode,
      String errMsg) {
    return ExtPointPaymentTransaction.builder()
        .payTransactionId(transaction.getId())
        .pointTransactionId(transaction.getExtPayTransactionId())
        .resultStatus(ExtOperationResultStatus.FAILED)
        .domainStatus(PaymentTransactionStatus.FAILED)
        .pointResponseCode(responseCode)
        .pointErrCode(errCode)
        .pointErrMessage(errMsg)
        .pointOperation(operationType)
        .build();
  }

  public static ExtPointPaymentTransaction timeout(
      PaymentTransaction transaction, ExtOperationType operationType, String errMsg) {
    return ExtPointPaymentTransaction.builder()
        .payTransactionId(transaction.getId())
        .pointTransactionId(transaction.getExtPayTransactionId())
        .resultStatus(ExtOperationResultStatus.TIMEOUT)
        .domainStatus(PaymentTransactionStatus.PENDING)
        .pointResponseCode(null)
        .pointErrCode(null)
        .pointErrMessage(errMsg)
        .pointOperation(operationType)
        .build();
  }
}
