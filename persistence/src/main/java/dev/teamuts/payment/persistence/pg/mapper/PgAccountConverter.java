package dev.teamuts.payment.persistence.pg.mapper;

import dev.teamuts.payment.domain.pg.model.PgAccount;
import dev.teamuts.payment.persistence.pg.entity.PgAccountJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class PgAccountConverter {
  public PgAccount covertToDomainModel(PgAccountJpaEntity entity) {
    return PgAccount.fromDatabase(
        entity.getId(),
        entity.getMemberId(),
        entity.getPgAccountId(),
        entity.getPgProvider(),
        entity.getStatus());
  }

  public PgAccountJpaEntity covertToJpaEntity(PgAccount model) {
    return PgAccountJpaEntity.newEntity(
        model.getMemberId(), model.getPgAccountId(), model.getPgProvider(), model.getStatus());
  }
}
