package dev.teamuts.payment.domain.pg.usecase;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.constant.PgRequestType;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgWebhookEventDto;
import dev.teamuts.payment.domain.pg.service.ExtPgServiceProvider;
import dev.teamuts.shared.domain.annotation.UseCase;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class ParseValidPgWebhookEventUseCase {
  private final ExtPgServiceProvider pgServiceProvider;

  public ExtPgWebhookEventDto execute(
      PgRequestType requestType,
      ExternalPayProviderType extPayProvider,
      String secret,
      String payload) {

    return pgServiceProvider
        .getInstance(extPayProvider)
        .parseWebhookEvent(requestType, payload, secret);
  }
}
