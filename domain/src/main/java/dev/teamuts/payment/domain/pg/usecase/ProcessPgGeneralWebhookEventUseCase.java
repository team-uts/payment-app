package dev.teamuts.payment.domain.pg.usecase;

import dev.teamuts.payment.domain.pg.constant.PgRequestType;
import dev.teamuts.payment.domain.pg.constant.PgWebhookEventProcessResultType;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgWebhookEventDto;
import dev.teamuts.payment.domain.pg.facade.PgExternalRequestFacade;
import dev.teamuts.payment.domain.pg.facade.PgWebhookEventProcessorProvider;
import dev.teamuts.payment.domain.pg.model.PgExternalRequest;
import dev.teamuts.payment.domain.pg.service.PgExternalRequestService;
import dev.teamuts.shared.data.annotation.AppTransactional;
import dev.teamuts.shared.domain.annotation.UseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class ProcessPgGeneralWebhookEventUseCase implements ProcessPgWebhookEventUseCase {
  private final PgExternalRequestService pgExternalRequestService;
  private final PgExternalRequestFacade pgExternalRequestFacade;
  private final PgWebhookEventProcessorProvider webhookEventProcessorProvider;

  @Override
  public boolean supports(PgRequestType key) {
    return key == PgRequestType.PAYMENT_METHOD_SETUP;
  }

  /**
   * {@link AppTransactional} should not be declared here.
   *
   * <p>In MySQL which has MVCC feature and default isolation level of REPEATABLE_READ, one tx will
   * read the data commited before the tx started.
   *
   * <p>That means if outer tx creates new webhook PGExternalRequest through inner separate tx, the
   * outer tx will not read the new record when processing the association. (Even though the inner
   * tx is committed). Therefore, the entire process should be executed within a separate
   * transaction to ensure data consistency.
   */
  @Override
  public void execute(ExtPgWebhookEventDto event) {
    // If the event is not succeeded, just return and leave this processor.
    if (event.isNotSucceeded()) {
      log.info("Webhook event is not succeeded. Skipped ({})", event.getBaseInfoForLog());
      return;
    }

    // register new PGExternalRequest for the webhook event
    // Be careful here that REPEATABLE_READ isolation level of MySQL could cause issues.
    PgExternalRequest webhookRequest =
        pgExternalRequestFacade.getWebhookRequestOrCreateInitWebhookRequest(event);

    // For idempotency, skip processing the event if the webhook is already completed
    if (webhookRequest.isCompleted()) {
      log.info("Webhook event is already processed. Skipped ({})", event.getBaseInfoForLog());
      return;
    }

    // process the event data based on the pg webhook type when the event is succeeded
    PgWebhookEventProcessResultType processResultType =
        webhookEventProcessorProvider.getInstance(event.getRequestType()).processEvent(event);

    // retrieve base PGExternalRequest of webhook event
    PgExternalRequest sourceRequest =
        pgExternalRequestService.getPgExternalRequest(
            event.getOriginObjectId(),
            event.getExtPayProvider(),
            event.getMemberId(),
            event.getPgBaseOperationName());

    // associate the new PGExternalRequest with the source PGExternalRequest
    // and update the status of the webhook PGExternalRequest
    pgExternalRequestService.associateWithSourceAfterProcessWebhook(
        webhookRequest, sourceRequest, processResultType);

    // update the base PGExternalRequest status to COMPLETED
    pgExternalRequestService.completeSourceRequest(sourceRequest);
  }
}
