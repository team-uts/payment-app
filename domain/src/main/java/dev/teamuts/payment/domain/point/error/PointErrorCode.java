package dev.teamuts.payment.domain.point.error;

import dev.teamuts.shared.error.constant.ErrorCode;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum PointErrorCode implements ErrorCode {
  NOT_AVAILABLE_POINT_USAGE("POINT-0101", HttpStatus.BAD_REQUEST),
  NOT_AVAILABLE_POINT_TRANSACTION("POINT-0102", HttpStatus.BAD_REQUEST),
  ;

  private final String code;
  private final HttpStatus httpStatus;

  @Override
  public @NonNull String getMessageKey() {
    return "point." + name();
  }
}
