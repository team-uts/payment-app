package dev.teamuts.payment.domain.pg.error;

import dev.teamuts.payment.domain.payment.model.ExtPaymentTransaction;
import dev.teamuts.shared.error.exception.ApiInternalException;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@Getter
public class ExtPaymentApiException extends ApiInternalException {
  private final Long transactionId;
  private final String pgResponseCode;
  private final String pgErrorCode;
  private final String pgErrorMessage;
  private final String pgOperationName;

  @Builder(access = AccessLevel.PRIVATE)
  private ExtPaymentApiException(
      String errorMessage,
      Long transactionId,
      String pgResponseCode,
      String pgErrorCode,
      String pgErrorMessage,
      String pgOperationName) {
    super(errorMessage);
    this.transactionId = transactionId;
    this.pgResponseCode = pgResponseCode;
    this.pgErrorCode = pgErrorCode;
    this.pgErrorMessage = pgErrorMessage;
    this.pgOperationName = pgOperationName;
  }

  public static ExtPaymentApiException transactionFailed(ExtPaymentTransaction pgTransaction) {
    return ExtPaymentApiException.builder()
        .errorMessage("External Payment Gateway Transaction API call failed")
        .transactionId(pgTransaction.getPayTransactionId())
        .pgResponseCode(pgTransaction.getExtResponseCode())
        .pgErrorCode(pgTransaction.getExtErrCode())
        .pgErrorMessage(pgTransaction.getExtErrMessage())
        .pgOperationName(pgTransaction.getExtOperation().name())
        .build();
  }
}
