package dev.teamuts.payment.domain.pg.port.persistence;

import dev.teamuts.payment.domain.pg.model.PgExternalRequest;

public interface PgExternalRequestStorePort {
  PgExternalRequest storeNew(PgExternalRequest pgExternalRequest);
}
