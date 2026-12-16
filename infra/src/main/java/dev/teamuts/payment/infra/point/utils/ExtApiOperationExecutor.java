package dev.teamuts.payment.infra.point.utils;

import dev.teamuts.payment.domain.payment.constant.ExtOperationType;
import dev.teamuts.payment.infra.common.error.InfraErrorCode;
import dev.teamuts.payment.infra.common.error.InfraException;
import dev.teamuts.shared.http.response.ApiCommonResponse;
import dev.teamuts.shared.http.response.ErrorResponse;
import java.net.SocketTimeoutException;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import java.util.stream.Stream;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Component
@RequiredArgsConstructor
public class ExtApiOperationExecutor {
  public OperationReady operation(ExtOperationType operationType) {
    return new OperationReady(operationType);
  }

  @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
  public static final class OperationReady {

    private final ExtOperationType operationType;

    public <R> ApiOperation<R> call(Supplier<ApiCommonResponse<R>> apiOperation) {
      return new ApiOperation<>(operationType, apiOperation);
    }
  }

  @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
  public static final class ApiOperation<R> {
    private final ExtOperationType operationType;
    private final Supplier<ApiCommonResponse<R>> apiCall;

    public <T> OperationHandler<R, T> then(BiFunction<ExtOperationType, R, T> responseMapper) {
      return new OperationHandler<>(operationType, apiCall, responseMapper);
    }
  }

  @Slf4j
  @RequiredArgsConstructor(access = AccessLevel.PRIVATE)
  public static final class OperationHandler<R, T> {
    private final ExtOperationType operationType;
    private final Supplier<ApiCommonResponse<R>> apiCall;
    private final BiFunction<ExtOperationType, R, T> responseMapper;
    private BiFunction<ExtOperationType, ErrorResponse, T> failureHandler;
    private BiFunction<ExtOperationType, RestClientException, T> clientExceptionHandler;
    private BiFunction<ExtOperationType, Exception, T> exceptionHandler;

    public OperationHandler<R, T> onFailure(
        BiFunction<ExtOperationType, ErrorResponse, T> failureHandler) {
      this.failureHandler = failureHandler;
      return this;
    }

    public OperationHandler<R, T> onClientException(
        BiFunction<ExtOperationType, RestClientException, T> handler) {
      this.clientExceptionHandler = handler;
      return this;
    }

    public OperationHandler<R, T> onException(BiFunction<ExtOperationType, Exception, T> handler) {
      this.exceptionHandler = handler;
      return this;
    }

    /**
     * Execute the API operation and handle the response, including success, failure, and
     * exceptions. Handle Rest Client exceptions and other exceptions
     */
    public T execute() {
      try {
        ApiCommonResponse<R> response = apiCall.get();

        // handle invalid response
        if (response == null || (response.getData() == null && response.getError() == null)) {
          throw InfraException.extApiCallError(
              InfraErrorCode.CLIENT_INVALID_RESPONSE, operationType);
        }

        // handle 2xx failure response
        if (response.is2xxFailure()) {
          return handle2xxFailure(response.getError());
        }

        // handle success response
        return responseMapper.apply(operationType, response.getData());
      } catch (ResourceAccessException e) {
        // for catching timeout exceptions
        Class<? extends Throwable> exception =
            Stream.<Class<? extends Throwable>>of(
                    HttpConnectTimeoutException.class,
                    SocketTimeoutException.class,
                    HttpTimeoutException.class)
                .filter(e::contains)
                .findFirst()
                .orElse(e.getClass());

        log.error(
            "[{}] Exception: {}, Msg: {}",
            operationType.name(),
            exception.getSimpleName(),
            e.getMessage());

        if (clientExceptionHandler != null) {
          return clientExceptionHandler.apply(operationType, e);
        }

        throw InfraException.extApiCallError(InfraErrorCode.CLIENT_CALL_FAILED, operationType);
      } catch (RestClientResponseException e) {
        // for catching HTTP response errors (4xx, 5xx)
        log.error(
            "[{}] Exception: {}, Status: {}, Msg: {}",
            operationType.name(),
            e.getClass().getSimpleName(),
            e.getStatusCode().value(),
            e.getMessage());

        if (clientExceptionHandler != null) {
          return clientExceptionHandler.apply(operationType, e);
        }

        throw InfraException.extApiCallError(InfraErrorCode.CLIENT_CALL_FAILED, operationType);
      } catch (RestClientException e) {
        // for catching other REST client exceptions
        log.error("[{}] RestClientException, Msg: {}", operationType.name(), e.getMessage());

        if (clientExceptionHandler != null) {
          return clientExceptionHandler.apply(operationType, e);
        }

        throw InfraException.extApiCallError(InfraErrorCode.CLIENT_CALL_FAILED, operationType);
      } catch (Exception e) {
        // for catching unexpected exceptions
        log.error(
            "[{}] Exception {}, Msg: {}",
            operationType.name(),
            e.getClass().getSimpleName(),
            e.getMessage());

        if (exceptionHandler != null) {
          return exceptionHandler.apply(operationType, e);
        }

        if (e instanceof InfraException) {
          throw e;
        }

        throw InfraException.extApiCallError(InfraErrorCode.CLIENT_CALL_FAILED, operationType);
      }
    }

    private T handle2xxFailure(ErrorResponse error) {
      if (failureHandler != null && error != null) {
        return failureHandler.apply(operationType, error);
      }

      throw InfraException.extApiCallError(InfraErrorCode.CLIENT_OPERATION_FAILED, operationType);
    }
  }
}
