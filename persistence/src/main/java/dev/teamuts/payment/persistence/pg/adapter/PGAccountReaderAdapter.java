package dev.teamuts.payment.persistence.pg.adapter;

import dev.teamuts.payment.domain.pg.constant.PgProviderType;
import dev.teamuts.payment.domain.pg.error.PgAccountErrorCode;
import dev.teamuts.payment.domain.pg.model.PgAccount;
import dev.teamuts.payment.domain.pg.port.persistence.PGAccountReaderPort;
import dev.teamuts.payment.persistence.pg.mapper.PGAccountConverter;
import dev.teamuts.payment.persistence.pg.repository.PGAccountRepository;
import dev.teamuts.shared.domain.annotation.PersistenceAdapter;
import dev.teamuts.shared.error.exception.BusinessException;
import dev.teamuts.shared.error.exception.ErrorArguments;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@PersistenceAdapter
@RequiredArgsConstructor
public class PGAccountReaderAdapter implements PGAccountReaderPort {
  private final PGAccountRepository pgAccountRepository;
  private final PGAccountConverter pgAccountConverter;

  @Override
  public Optional<PgAccount> retrieveOneOrNullByUnique(Long memberId, PgProviderType pgProvider) {
    return pgAccountRepository
        .findByMemberIdAndPgProvider(memberId, pgProvider)
        .map(pgAccountConverter::covertToDomainModel);
  }

  @Override
  public PgAccount retrieveOneByUnique(Long memberId, PgProviderType pgProvider) {
    return pgAccountRepository
        .findByMemberIdAndPgProvider(memberId, pgProvider)
        .map(pgAccountConverter::covertToDomainModel)
        .orElseThrow(() ->
            BusinessException.of(
                PgAccountErrorCode.NOT_FOUND_WITH_MEMBER, ErrorArguments.of(memberId)));
  }
}
