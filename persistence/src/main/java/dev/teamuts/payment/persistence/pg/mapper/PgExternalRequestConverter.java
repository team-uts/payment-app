package dev.teamuts.payment.persistence.pg.mapper;

import dev.teamuts.payment.domain.pg.model.PgExternalRequest;
import dev.teamuts.payment.persistence.pg.entity.PgExternalRequestJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class PgExternalRequestConverter {
  public PgExternalRequest covertToDomainModel(PgExternalRequestJpaEntity entity) {
    return PgExternalRequest.fromDatabase(
        entity.getId(),
        entity.getPgRequestId(),
        entity.getMemberId(),
        entity.getSourceRequestId(),
        entity.getPgProvider(),
        entity.getRequestType(),
        entity.getExtOperation(),
        entity.getExtDetailedMessage(),
        entity.getExtProviderSecret(),
        entity.getStatus());
  }

  public PgExternalRequestJpaEntity covertToJpaEntity(PgExternalRequest model) {
    return PgExternalRequestJpaEntity.newEntity(
        model.getPgRequestId(),
        model.getMemberId(),
        model.getSourceRequestId(),
        model.getPgProvider(),
        model.getRequestType(),
        model.getExtOperation(),
        model.getExtDetailedMessage(),
        model.getProviderSecret(),
        model.getStatus());
  }
}
