package dev.teamuts.payment.persistence.pg.repository;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.persistence.pg.entity.PgExternalRequestJpaEntity;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface PgExternalRequestRepository
    extends JpaRepository<PgExternalRequestJpaEntity, Long> {
  Optional<PgExternalRequestJpaEntity>
      findTopByPgRequestIdAndMemberIdAndPgProviderAndExtOperationOrderByIdDesc(
          String pgRequestId,
          Long memberId,
          ExternalPayProviderType pgProvider,
          String extOperation);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  Optional<PgExternalRequestJpaEntity> findLockById(Long id);

  Optional<PgExternalRequestJpaEntity>
      findTopByPgRequestIdAndMemberIdAndPgProviderAndExtOperationAndExtDetailedMessageOrderByIdDesc(
          String pgRequestId,
          Long memberId,
          ExternalPayProviderType pgProvider,
          String extOperation,
          String extDetailedMessage);
}
