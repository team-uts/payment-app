package dev.teamuts.payment.domain.pg.usecase;

import dev.teamuts.payment.domain.pg.constant.PgRequestType;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgWebhookEventDto;
import dev.teamuts.payment.domain.pg.error.PgProviderErrorCode;
import dev.teamuts.shared.domain.annotation.UseCase;
import dev.teamuts.shared.error.exception.SystemException;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class ProcessPgPaymentEventUseCase implements ProcessPgWebhookEventUseCase {
  @Override
  public boolean supports(PgRequestType key) {
    return key == PgRequestType.PAYMENT;
  }

  @Override
  public void execute(ExtPgWebhookEventDto event) {
    try {
      // TODO
    } catch (Exception e) {
      // return 5xx to PG provider to retry the webhook event processing
      throw SystemException.of(PgProviderErrorCode.WEBHOOK_PAYMENT_PROCESSING_FAILED);
    }
  }
}
