package dev.teamuts.payment.domain.pg.port.persistence;

import dev.teamuts.payment.domain.pg.constant.PgProviderType;
import dev.teamuts.payment.domain.pg.model.PgAccount;
import java.util.Optional;

public interface PGAccountReaderPort {
  Optional<PgAccount> retrieveOneOrNullByUnique(Long memberId, PgProviderType pgProvider);

  PgAccount retrieveOneByUnique(Long memberId, PgProviderType pgProvider);
}
