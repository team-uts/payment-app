package dev.teamuts.payment.infra.common.helper;

import dev.teamuts.payment.infra.common.error.InfraErrorCode;
import dev.teamuts.payment.infra.common.error.InfraException;
import dev.teamuts.shared.http.response.ApiCommonResponse;
import dev.teamuts.shared.http.response.ApiResultType;
import dev.teamuts.shared.http.response.ErrorResponse;
import java.net.SocketTimeoutException;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.function.Supplier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

@Slf4j
@Component
public class ApiResponseExecutor {
  public <T> T execute(Supplier<ApiCommonResponse<T>> apiCall) {
    try {
      ApiCommonResponse<T> response = apiCall.get();

      if (response == null) {
        log.error("API response is null");
        throw InfraException.of(InfraErrorCode.CLIENT_INVALID_RESPONSE);
      }

      if (response.getResult() != ApiResultType.SUCCESS) {
        handleErrorResponse(response.getError());
      }

      if (response.getData() == null) {
        log.error("API response data is null for successful response");
        throw InfraException.of(InfraErrorCode.CLIENT_INVALID_RESPONSE);
      }

      return response.getData();
    } catch (ResourceAccessException e) {
      if (e.contains(HttpConnectTimeoutException.class)) {
        log.error("HttpConnectTimeoutException occurred during API call", e);
        throw InfraException.of(InfraErrorCode.CLIENT_CONNECTION_TIMEOUT);
      }

      if (e.contains(SocketTimeoutException.class) || e.contains(HttpTimeoutException.class)) {
        log.error("Read timeout occurred during API call", e);
        throw InfraException.of(InfraErrorCode.CLIENT_READ_TIMEOUT);
      }

      log.error("ResourceAccessException occurred during API call", e);
      throw InfraException.of(InfraErrorCode.CLIENT_UNEXPECTED_ERROR);
    } catch (RestClientException e) {
      log.error("RestClientException occurred during API call", e);
      throw InfraException.of(InfraErrorCode.CLIENT_UNEXPECTED_ERROR);
    }
  }

  private void handleErrorResponse(ErrorResponse error) {
    if (error != null) {
      log.error(
          "API response indicates failure: code={}, message={}",
          error.getCode(),
          error.getMessage());

      throw InfraException.of(InfraErrorCode.CLIENT_INVALID_RESPONSE);
    }

    throw InfraException.of(
        InfraErrorCode.CLIENT_INVALID_RESPONSE, "API response indicates failure: " + error);
  }
}
