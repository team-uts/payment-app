package dev.teamuts.payment.domain.common.external;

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
  private String extOperationName;

  public boolean isFailed() {
    return resultStatus == ExtOperationResultStatus.FAILED;
  }

  public boolean isNotInvalidRequest() {
    return resultStatus != ExtOperationResultStatus.INVALID_REQUEST;
  }
}
