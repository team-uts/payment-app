package dev.teamuts.payment.domain.pg.port.persistence;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.model.PGExternalRequest;
import java.util.Optional;

public interface PgExternalRequestReaderPort {
  PGExternalRequest retrieveSingleByParameters(
      String pgRequestId,
      ExternalPayProviderType extPayProvider,
      Long memberId,
      String extOperation);

  Optional<PGExternalRequest> retrieveSingleOrNullByParameters(
      String pgRequestId,
      ExternalPayProviderType extProvider,
      Long memberId,
      String extOperation,
      String extDetailedMessage);
}
