package dev.teamuts.payment.domain.pg.service;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPGAccountDto;
import dev.teamuts.payment.domain.pg.model.PgAccount;
import dev.teamuts.payment.domain.pg.port.persistence.PGAccountStorePort;
import dev.teamuts.payment.domain.pg.port.persistence.PgAccountReaderPort;
import dev.teamuts.shared.data.annotation.AppTransactional;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PgAccountService {
  private final PgAccountReaderPort pgAccountReaderPort;
  private final PGAccountStorePort pgAccountStorePort;
  private final ExtPGServiceProvider pgServiceProvider;

  public Optional<PgAccount> getPgAccountOrNull(
      Long memberId, ExternalPayProviderType extPayProvider) {
    return pgAccountReaderPort.retrieveOneOrNullByUnique(memberId, extPayProvider);
  }

  public PgAccount getPgAccountByMemberId(Long memberId, ExternalPayProviderType pgProvider) {
    return pgAccountReaderPort.retrieveOneByUnique(memberId, pgProvider);
  }

  @AppTransactional
  public PgAccount registerPGAccount(
      Long memberId, String email, ExternalPayProviderType pgProvider) {
    ExtPGAccountDto extPGAccount =
        pgServiceProvider.getInstance(pgProvider).createNewAccount(memberId, email);

    PgAccount newPgAccount = PgAccount.newActivated(extPGAccount);

    return pgAccountStorePort.storeNew(newPgAccount);
  }
}
