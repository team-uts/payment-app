package dev.teamuts.payment.domain.pg.port.persistence;

import dev.teamuts.payment.domain.pg.constant.ExternalProviderType;
import dev.teamuts.payment.domain.pg.model.PgAccount;
import java.util.Optional;

public interface PgAccountReaderPort {
  Optional<PgAccount> retrieveOneOrNullByUnique(Long memberId, ExternalProviderType pgProvider);

  PgAccount retrieveOneByUnique(Long memberId, ExternalProviderType pgProvider);
}
