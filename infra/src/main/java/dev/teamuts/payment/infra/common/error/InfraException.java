package dev.teamuts.payment.infra.common.error;

import dev.teamuts.payment.domain.payment.constant.ExtOperationType;
import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.shared.error.constant.SystemErrorCode;
import dev.teamuts.shared.error.exception.SystemException;

public class InfraException extends SystemException {
  private InfraException(SystemErrorCode errorCode, String logMessage, String detailedMessage) {
    super(errorCode, logMessage, detailedMessage);
  }

  public static InfraException of(InfraErrorCode errorCode, String logMessage) {
    return new InfraException(errorCode, logMessage, null);
  }

  public static InfraException pgOperationError(
      InfraErrorCode errorCode, ExternalPayProviderType extPayProvider, String operationType) {
    return new InfraException(
        errorCode, "[%s] %s - failed".formatted(extPayProvider, operationType), null);
  }

  public static InfraException extApiCallError(
      InfraErrorCode errorCode, ExtOperationType operationType) {
    return new InfraException(errorCode, "[%s] - failed".formatted(operationType), null);
  }
}
