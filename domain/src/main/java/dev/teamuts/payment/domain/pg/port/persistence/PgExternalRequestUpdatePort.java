package dev.teamuts.payment.domain.pg.port.persistence;

import dev.teamuts.payment.domain.pg.model.PgExternalRequest;

public interface PgExternalRequestUpdatePort {
  void updateStatus(PgExternalRequest pgExternalRequest);

  void updateSourceRequestIdAndStatus(PgExternalRequest pgExternalRequest);
}
