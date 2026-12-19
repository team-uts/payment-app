package dev.teamuts.payment.domain.pg.port.persistence;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.model.PgAccount;
import java.util.Optional;

public interface PgAccountReaderPort {
  Optional<PgAccount> retrieveOneOrNullByUnique(Long memberId, ExternalPayProviderType pgProvider);

  PgAccount retrieveOneByUnique(Long memberId, ExternalPayProviderType pgProvider);
}
