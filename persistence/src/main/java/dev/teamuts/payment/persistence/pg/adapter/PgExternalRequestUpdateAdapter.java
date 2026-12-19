package dev.teamuts.payment.persistence.pg.adapter;

import dev.teamuts.payment.domain.pg.model.PgExternalRequest;
import dev.teamuts.payment.domain.pg.port.persistence.PgExternalRequestUpdatePort;
import dev.teamuts.payment.persistence.pg.entity.PgExternalRequestJpaEntity;
import dev.teamuts.payment.persistence.pg.repository.PgExternalRequestRepository;
import dev.teamuts.shared.data.PersistenceException;
import dev.teamuts.shared.data.annotation.AppTransactional;
import dev.teamuts.shared.domain.annotation.PersistenceAdapter;
import lombok.RequiredArgsConstructor;

@AppTransactional
@PersistenceAdapter
@RequiredArgsConstructor
public class PgExternalRequestUpdateAdapter implements PgExternalRequestUpdatePort {
  private final PgExternalRequestRepository pgExternalRequestRepository;

  @Override
  public void updateStatus(PgExternalRequest pgExternalRequest) {
    PgExternalRequestJpaEntity entity =
        pgExternalRequestRepository
            .findLockById(pgExternalRequest.getId())
            .orElseThrow(() -> PersistenceException.notFound(pgExternalRequest));

    entity.updateStatus(pgExternalRequest.getStatus());
  }

  @Override
  public void updateSourceRequestIdAndStatus(PgExternalRequest pgExternalRequest) {
    PgExternalRequestJpaEntity entity =
        pgExternalRequestRepository
            .findLockById(pgExternalRequest.getId())
            .orElseThrow(() -> PersistenceException.notFound(pgExternalRequest));

    entity.updateStatus(pgExternalRequest.getStatus());
    entity.updateSourceRequestId(pgExternalRequest.getSourceRequestId());
  }
}
