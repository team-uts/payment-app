package dev.teamuts.payment.persistence.pg.repository;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.persistence.pg.entity.PgAccountJpaEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PgAccountRepository extends JpaRepository<PgAccountJpaEntity, Long> {
  Optional<PgAccountJpaEntity> findByMemberIdAndPgProvider(
      Long memberId, ExternalPayProviderType pgProvider);
}
