package dev.teamuts.payment.infra.common.error;

import dev.teamuts.shared.error.constant.SystemErrorCode;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum InfraErrorCode implements SystemErrorCode {
  PG_OPERATION_ERROR("PG-0011"),
  PG_WEBHOOK_DESERIALIZATION_FAILED("PG-0101"),

  CLIENT_READ_TIMEOUT("EXTAPI-0001"),
  CLIENT_CONNECTION_TIMEOUT("EXTAPI-0002"),
  CLIENT_INVALID_RESPONSE("EXTAPI-0003"),
  CLIENT_UNEXPECTED_ERROR("EXTAPI-0004"),
  CLIENT_CALL_FAILED("EXTAPI-0005"),
  CLIENT_OPERATION_FAILED("EXTAPI-0006");

  private final String code;
  // Infra layer errors > Internal Server Error (500)
  private final HttpStatus httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;

  @Override
  public @NonNull String getMessageKey() {
    return "infra." + name();
  }
}
