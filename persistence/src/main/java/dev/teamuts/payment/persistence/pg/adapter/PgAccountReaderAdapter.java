package dev.teamuts.payment.persistence.pg.adapter;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.error.PgAccountErrorCode;
import dev.teamuts.payment.domain.pg.model.PgAccount;
import dev.teamuts.payment.domain.pg.port.persistence.PgAccountReaderPort;
import dev.teamuts.payment.persistence.pg.mapper.PgAccountConverter;
import dev.teamuts.payment.persistence.pg.repository.PgAccountRepository;
import dev.teamuts.shared.domain.annotation.PersistenceAdapter;
import dev.teamuts.shared.error.exception.BusinessException;
import dev.teamuts.shared.error.exception.ErrorArguments;
import java.util.Optional;
import lombok.RequiredArgsConstructor;

@PersistenceAdapter
@RequiredArgsConstructor
public class PgAccountReaderAdapter implements PgAccountReaderPort {
  private final PgAccountRepository pgAccountRepository;
  private final PgAccountConverter pgAccountConverter;

  @Override
  public Optional<PgAccount> retrieveOneOrNullByUnique(
      Long memberId, ExternalPayProviderType pgProvider) {
    return pgAccountRepository
        .findByMemberIdAndPgProvider(memberId, pgProvider)
        .map(pgAccountConverter::covertToDomainModel);
  }

  @Override
  public PgAccount retrieveOneByUnique(Long memberId, ExternalPayProviderType pgProvider) {
    return pgAccountRepository
        .findByMemberIdAndPgProvider(memberId, pgProvider)
        .map(pgAccountConverter::covertToDomainModel)
        .orElseThrow(() ->
            BusinessException.of(
                PgAccountErrorCode.NOT_FOUND_WITH_MEMBER, ErrorArguments.of(memberId)));
  }
}
