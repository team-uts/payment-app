package dev.teamuts.payment.domain.pg.service;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.constant.PgWebhookEventProcessResultType;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgPaymentMethodOperationDto;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgWebhookEventDto;
import dev.teamuts.payment.domain.pg.model.PgAccount;
import dev.teamuts.payment.domain.pg.model.PgExternalRequest;
import dev.teamuts.payment.domain.pg.port.persistence.PgExternalRequestReaderPort;
import dev.teamuts.payment.domain.pg.port.persistence.PgExternalRequestStorePort;
import dev.teamuts.payment.domain.pg.port.persistence.PgExternalRequestUpdatePort;
import dev.teamuts.shared.data.annotation.AppTransactional;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@AppTransactional
public class PgExternalRequestService {
  private final PgExternalRequestReaderPort pgExternalRequestReaderPort;
  private final PgExternalRequestStorePort pgExternalRequestStorePort;
  private final PgExternalRequestUpdatePort pgExternalRequestUpdatePort;
  private final ExtPgServiceProvider pgServiceProvider;

  public PgExternalRequest storeInitPaymentMethodRequest(PgAccount pgAccount) {
    ExtPgPaymentMethodOperationDto response =
        pgServiceProvider
            .getInstance(pgAccount.getPgProvider())
            .setupPaymentMethodRequest(pgAccount);

    PgExternalRequest newExternalRequest = PgExternalRequest.initPaymentMethodSetup(response);

    return pgExternalRequestStorePort.storeNew(newExternalRequest);
  }

  public PgExternalRequest getPgExternalRequest(
      String pgRequestId,
      ExternalPayProviderType extPayProvider,
      Long memberId,
      String extOperation) {
    return pgExternalRequestReaderPort.retrieveSingleByParameters(
        pgRequestId, extPayProvider, memberId, extOperation);
  }

  public Optional<PgExternalRequest> getPgExternalRequestOrNull(
      ExternalPayProviderType pgProvider,
      Long memberId,
      String pgRequestId,
      String extOperation,
      String extDetailedMessage) {
    return pgExternalRequestReaderPort.retrieveSingleOrNullByParameters(
        pgRequestId, pgProvider, memberId, extOperation, extDetailedMessage);
  }

  /**
   * Registers new PGExternalRequest for a webhook event.
   *
   * @param webhookEvent The webhook event data.
   * @return The newly created PGExternalRequest.
   */
  public PgExternalRequest createInitWebhookRequest(ExtPgWebhookEventDto webhookEvent) {
    PgExternalRequest newPgExternalRequest = PgExternalRequest.initWebhookEvent(webhookEvent);

    return pgExternalRequestStorePort.storeNew(newPgExternalRequest);
  }

  public void associateWithSourceAfterProcessWebhook(
      PgExternalRequest targetRequest,
      PgExternalRequest sourceRequest,
      PgWebhookEventProcessResultType processResultType) {
    targetRequest.associateWithSource(sourceRequest);
    targetRequest.updateStatusBasedOnWebhookProcessingResult(processResultType);

    pgExternalRequestUpdatePort.updateSourceRequestIdAndStatus(targetRequest);
  }

  public void completeSourceRequest(PgExternalRequest pgExternalRequest) {
    pgExternalRequest.completed();

    pgExternalRequestUpdatePort.updateStatus(pgExternalRequest);
  }
}
