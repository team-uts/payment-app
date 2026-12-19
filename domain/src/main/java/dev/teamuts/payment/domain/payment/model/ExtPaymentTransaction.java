package dev.teamuts.payment.domain.payment.model;

import dev.teamuts.payment.domain.payment.constant.ExtOperationType;
import dev.teamuts.payment.domain.payment.constant.PaymentTransactionStatus;
import dev.teamuts.payment.domain.pg.constant.ExtOperationResultStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public abstract class ExtPaymentTransaction {
  private Long payTransactionId; // Internal payment transaction ID
  private String extTransactionId; // External transaction ID from the payment gateway or point
  private ExtOperationResultStatus resultStatus;
  private PaymentTransactionStatus domainStatus;
  private String extResponseCode; // external transaction status from the payment gateway or point
  private String extErrCode;
  private String extErrMessage;
  private ExtOperationType extOperation;

  public boolean isFailed() {
    return resultStatus == ExtOperationResultStatus.FAILED;
  }

  // includes Ext transaction not found case (invalid_request)
  public boolean isNotInvalidRequest() {
    return resultStatus != ExtOperationResultStatus.INVALID_REQUEST;
  }
}
