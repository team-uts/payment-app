package dev.teamuts.payment.persistence.pg.adapter;

import dev.teamuts.payment.domain.pg.model.PgExternalRequest;
import dev.teamuts.payment.domain.pg.port.persistence.PgExternalRequestStorePort;
import dev.teamuts.payment.persistence.pg.entity.PgExternalRequestJpaEntity;
import dev.teamuts.payment.persistence.pg.mapper.PgExternalRequestConverter;
import dev.teamuts.payment.persistence.pg.repository.PgExternalRequestRepository;
import dev.teamuts.shared.domain.annotation.PersistenceAdapter;
import lombok.RequiredArgsConstructor;

@PersistenceAdapter
@RequiredArgsConstructor
public class PgExternalRequestStoreAdapter implements PgExternalRequestStorePort {
  private final PgExternalRequestRepository pgExternalRequestRepository;
  private final PgExternalRequestConverter pgExternalRequestConverter;

  @Override
  public PgExternalRequest storeNew(PgExternalRequest pgExternalRequest) {
    PgExternalRequestJpaEntity newEntity =
        pgExternalRequestConverter.covertToJpaEntity(pgExternalRequest);

    PgExternalRequestJpaEntity savedEntity = pgExternalRequestRepository.save(newEntity);

    return pgExternalRequestConverter.covertToDomainModel(savedEntity);
  }
}
