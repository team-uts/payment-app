package dev.teamuts.payment.domain.pg.usecase;

import dev.teamuts.payment.domain.pg.constant.ExternalProviderType;
import dev.teamuts.payment.domain.pg.constant.PGRequestType;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgWebhookEventDto;
import dev.teamuts.payment.domain.pg.service.ExtPGServiceProvider;
import dev.teamuts.shared.domain.annotation.UseCase;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class ParseValidPGWebhookEventUseCase {
  private final ExtPGServiceProvider pgServiceProvider;

  public ExtPgWebhookEventDto execute(
      PGRequestType requestType, ExternalProviderType extProvider, String secret, String payload) {

    return pgServiceProvider
        .getInstance(extProvider)
        .parseWebhookEvent(requestType, payload, secret);
  }
}
