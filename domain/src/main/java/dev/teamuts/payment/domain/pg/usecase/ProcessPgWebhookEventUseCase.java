package dev.teamuts.payment.domain.pg.usecase;

import dev.teamuts.payment.domain.pg.constant.PgRequestType;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgWebhookEventDto;
import dev.teamuts.shared.utils.provider.ProviderService;

public interface ProcessPgWebhookEventUseCase extends ProviderService<PgRequestType> {
  void execute(ExtPgWebhookEventDto event);
}
