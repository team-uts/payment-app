package dev.teamuts.payment.domain.pg.facade;

import dev.teamuts.payment.domain.pg.dto.infra.ExtPgWebhookEventDto;
import dev.teamuts.payment.domain.pg.model.PgExternalRequest;
import dev.teamuts.payment.domain.pg.service.PgExternalRequestService;
import dev.teamuts.shared.data.annotation.AppTransactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PgExternalRequestFacade {
  private final PgExternalRequestService pgExternalRequestService;

  @AppTransactional
  public PgExternalRequest getInitWebhookRequestOrCreateInitWebhookRequest(
      ExtPgWebhookEventDto event) {
    return pgExternalRequestService
        .getPgExternalRequestOrNull(
            event.getExtPayProvider(),
            event.getMemberId(),
            event.getPgRequestId(),
            event.getPgOperationName(),
            event.getPgDetailedMessage())
        .orElseGet(() -> pgExternalRequestService.createInitWebhookRequest(event));
  }
}
