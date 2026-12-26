package dev.teamuts.payment.domain.pg.error;

import dev.teamuts.shared.error.constant.SystemErrorCode;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum PgProviderErrorCode implements SystemErrorCode {
  WEBHOOK_VERIFICATION_FAILED("PGP-0001", HttpStatus.INTERNAL_SERVER_ERROR),
  WEBHOOK_PAYLOAD_PARSING_FAILED("PGP-0002", HttpStatus.INTERNAL_SERVER_ERROR),
  WEBHOOK_PAYMENT_PROCESSING_FAILED("PGP-0003", HttpStatus.INTERNAL_SERVER_ERROR),
  ;
  private final String code;
  private final HttpStatus httpStatus;

  @Override
  public String getMessageKey() {
    return "pg.provider." + name();
  }
}
