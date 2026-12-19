package dev.teamuts.payment.infra.point.mapper;

import dev.teamuts.payment.domain.payment.constant.ExtOperationType;
import dev.teamuts.payment.domain.payment.constant.PaymentTransactionStatus;
import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import dev.teamuts.payment.domain.pg.constant.ExtOperationResultStatus;
import dev.teamuts.payment.domain.point.model.ExtPointPaymentTransaction;
import dev.teamuts.payment.infra.common.error.InfraException;
import dev.teamuts.payment.infra.point.response.PointTransactionResponse;
import dev.teamuts.shared.http.response.ErrorResponse;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
public class PointPayTransactionConverter {
  public ExtPointPaymentTransaction convertResponseToModel(
      PaymentTransaction payTransaction,
      PointTransactionResponse pointTransaction,
      ExtOperationType operationType) {
    if (pointTransaction == null) {
      return ExtPointPaymentTransaction.fromPointNotFound(payTransaction, operationType);
    }

    // we've got point transaction successfully, we can mark it as completed.
    return ExtPointPaymentTransaction.fromPointWithResultOk(
        payTransaction,
        pointTransaction.transactionId().toString(),
        pointTransaction.transactionType(),
        null,
        null,
        operationType,
        PaymentTransactionStatus.COMPLETED);
  }

  /**
   * External Operation was succeeded > {@link ExtOperationResultStatus#SUCCEEDED} <br>
   * However, the request was failed due to business error. <br>
   * (http status: 200 OK, but response body contains error code and message.)
   */
  public ExtPointPaymentTransaction convertBusinessErrorToModel(
      PaymentTransaction payTransaction,
      ExtOperationType operationType,
      ErrorResponse errorResponse) {
    return ExtPointPaymentTransaction.fromPointWithResultOk(
        payTransaction,
        null,
        errorResponse.getType(),
        errorResponse.getCode(),
        errorResponse.getMessage(),
        operationType,
        PaymentTransactionStatus.FAILED);
  }

  public ExtPointPaymentTransaction convertToModelWithRestClientException(
      PaymentTransaction payTransaction, ExtOperationType operationType, RestClientException e) {
    if (e.contains(SocketTimeoutException.class) || e.contains(HttpTimeoutException.class)) {
      return ExtPointPaymentTransaction.timeout(payTransaction, operationType, e.getMessage());
    }

    if (e instanceof RestClientResponseException responseException) {
      return ExtPointPaymentTransaction.apiFailed(
          payTransaction,
          operationType,
          String.valueOf(responseException.getStatusCode().value()),
          null,
          responseException.getMessage());
    }

    return ExtPointPaymentTransaction.apiFailed(
        payTransaction, operationType, null, e.getClass().getSimpleName(), e.getMessage());
  }

  public ExtPointPaymentTransaction convertToModelWithException(
      PaymentTransaction payTransaction, ExtOperationType operationType, Exception e) {
    if (e instanceof InfraException infraException) {
      return ExtPointPaymentTransaction.apiFailed(
          payTransaction,
          operationType,
          String.valueOf(infraException.getErrorCode().getHttpStatus().value()),
          infraException.getErrorCode().getCode(),
          infraException.getLogMessage());
    }

    return ExtPointPaymentTransaction.apiFailed(
        payTransaction, operationType, null, e.getClass().getSimpleName(), e.getMessage());
  }
}
