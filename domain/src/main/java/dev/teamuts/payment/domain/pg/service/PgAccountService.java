package dev.teamuts.payment.domain.pg.service;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgAccountDto;
import dev.teamuts.payment.domain.pg.model.PgAccount;
import dev.teamuts.payment.domain.pg.port.persistence.PgAccountReaderPort;
import dev.teamuts.payment.domain.pg.port.persistence.PgAccountStorePort;
import dev.teamuts.shared.data.annotation.AppTransactional;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PgAccountService {
  private final PgAccountReaderPort pgAccountReaderPort;
  private final PgAccountStorePort pgAccountStorePort;
  private final ExtPgServiceProvider pgServiceProvider;

  public Optional<PgAccount> getPgAccountOrNull(
      Long memberId, ExternalPayProviderType extPayProvider) {
    return pgAccountReaderPort.retrieveOneOrNullByUnique(memberId, extPayProvider);
  }

  public PgAccount getPgAccountByMemberId(Long memberId, ExternalPayProviderType pgProvider) {
    return pgAccountReaderPort.retrieveOneByUnique(memberId, pgProvider);
  }

  @AppTransactional
  public PgAccount registerPgAccount(
      Long memberId, String email, ExternalPayProviderType pgProvider) {
    ExtPgAccountDto extPgAccount =
        pgServiceProvider.getInstance(pgProvider).createNewAccount(memberId, email);

    PgAccount newPgAccount = PgAccount.newActivated(extPgAccount);

    return pgAccountStorePort.storeNew(newPgAccount);
  }
}
