package dev.teamuts.payment.infra.pg.utils;

import com.stripe.exception.StripeException;
import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.infra.common.error.InfraErrorCode;
import dev.teamuts.payment.infra.common.error.InfraException;
import dev.teamuts.payment.infra.pg.constant.StripeOperationType;
import java.util.function.BiFunction;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

// TODO: handle other exceptions
@Slf4j
@Component
public class StripeOperationExecutor {
  private static final ExternalPayProviderType PG_PROVIDER = ExternalPayProviderType.STRIPE;

  public <T> T execute(
      StripeOperationType operationType,
      StripeOperation<T> operation,
      BiFunction<StripeException, StripeOperationType, T> stripeExceptionHandler,
      BiFunction<Exception, StripeOperationType, T> exceptionHandler) {
    try {
      return operation.execute(operationType);
    } catch (StripeException e) {
      log.error(
          "[{}] Exception: {}, Status: {}, Code: {}, Msg: {}",
          PG_PROVIDER,
          e.getClass().getSimpleName(),
          e.getStatusCode(),
          e.getCode(),
          e.getMessage());

      // Handle StripeException or other exceptions here if needed
      if (stripeExceptionHandler != null) {
        return stripeExceptionHandler.apply(e, operationType);
      }

      throw InfraException.pgOperationError(
          InfraErrorCode.PG_OPERATION_ERROR, PG_PROVIDER, operationType.name());
    } catch (Exception e) {
      log.error(
          "[{}] Exception: {}, Msg: {}", PG_PROVIDER, e.getClass().getSimpleName(), e.getMessage());

      if (exceptionHandler != null) {
        return exceptionHandler.apply(e, operationType);
      }

      throw InfraException.pgOperationError(
          InfraErrorCode.PG_OPERATION_ERROR, PG_PROVIDER, operationType.name());
    }
  }

  public <T> T execute(StripeOperationType operationType, StripeOperation<T> operation) {
    return execute(operationType, operation, null, null);
  }
}
