package dev.teamuts.payment.persistence.pg.adapter;

import dev.teamuts.payment.domain.pg.model.PgAccount;
import dev.teamuts.payment.domain.pg.port.persistence.PgAccountStorePort;
import dev.teamuts.payment.persistence.pg.entity.PgAccountJpaEntity;
import dev.teamuts.payment.persistence.pg.mapper.PgAccountConverter;
import dev.teamuts.payment.persistence.pg.repository.PgAccountRepository;
import dev.teamuts.shared.domain.annotation.PersistenceAdapter;
import lombok.RequiredArgsConstructor;

@PersistenceAdapter
@RequiredArgsConstructor
public class PgAccountStoreAdapter implements PgAccountStorePort {
  private final PgAccountRepository pgAccountRepository;
  private final PgAccountConverter pgAccountConverter;

  @Override
  public PgAccount storeNew(PgAccount pgAccount) {
    PgAccountJpaEntity newEntity = pgAccountConverter.covertToJpaEntity(pgAccount);

    PgAccountJpaEntity savedEntity = pgAccountRepository.save(newEntity);

    return pgAccountConverter.covertToDomainModel(savedEntity);
  }
}
