package dev.teamuts.payment.domain.point.error;

import dev.teamuts.shared.error.constant.ErrorCode;
import dev.teamuts.shared.error.exception.BusinessException;
import dev.teamuts.shared.error.exception.ErrorArguments;

public class PointException extends BusinessException {
  private PointException(ErrorCode errorCode) {
    super(errorCode);
  }

  private PointException(ErrorCode errorCode, Object... args) {
    super(errorCode, ErrorArguments.of(args));
  }

  public static PointException of(PointErrorCode errorCode, Object... args) {
    return new PointException(errorCode, args);
  }
}
