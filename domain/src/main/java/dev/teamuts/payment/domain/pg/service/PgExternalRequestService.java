package dev.teamuts.payment.domain.pg.service;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.constant.PGWebhookEventProcessResultType;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPGPaymentMethodOperationDto;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgWebhookEventDto;
import dev.teamuts.payment.domain.pg.model.PGExternalRequest;
import dev.teamuts.payment.domain.pg.model.PgAccount;
import dev.teamuts.payment.domain.pg.port.persistence.PGExternalRequestStorePort;
import dev.teamuts.payment.domain.pg.port.persistence.PGExternalRequestUpdatePort;
import dev.teamuts.payment.domain.pg.port.persistence.PgExternalRequestReaderPort;
import dev.teamuts.shared.data.annotation.AppTransactional;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@AppTransactional
public class PgExternalRequestService {
  private final PgExternalRequestReaderPort pgExternalRequestReaderPort;
  private final PGExternalRequestStorePort pgExternalRequestStorePort;
  private final PGExternalRequestUpdatePort pgExternalRequestUpdatePort;
  private final ExtPGServiceProvider pgServiceProvider;

  public PGExternalRequest storeInitPaymentMethodRequest(PgAccount pgAccount) {
    ExtPGPaymentMethodOperationDto response =
        pgServiceProvider
            .getInstance(pgAccount.getPgProvider())
            .setupPaymentMethodRequest(pgAccount);

    PGExternalRequest newExternalRequest = PGExternalRequest.initPaymentMethodSetup(response);

    return pgExternalRequestStorePort.storeNew(newExternalRequest);
  }

  public PGExternalRequest getPGExternalRequest(
      String pgRequestId,
      ExternalPayProviderType extPayProvider,
      Long memberId,
      String extOperation) {
    return pgExternalRequestReaderPort.retrieveSingleByParameters(
        pgRequestId, extPayProvider, memberId, extOperation);
  }

  public Optional<PGExternalRequest> getPGExternalRequestOrNull(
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
  public PGExternalRequest createInitWebhookRequest(ExtPgWebhookEventDto webhookEvent) {
    PGExternalRequest newPgExternalRequest = PGExternalRequest.initWebhookEvent(webhookEvent);

    return pgExternalRequestStorePort.storeNew(newPgExternalRequest);
  }

  public void associateWithSourceAfterProcessWebhook(
      PGExternalRequest targetRequest,
      PGExternalRequest sourceRequest,
      PGWebhookEventProcessResultType processResultType) {
    targetRequest.associateWithSource(sourceRequest);
    targetRequest.updateStatusBasedOnWebhookProcessingResult(processResultType);

    pgExternalRequestUpdatePort.updateSourceRequestIdAndStatus(targetRequest);
  }

  public void completeSourceRequest(PGExternalRequest pgExternalRequest) {
    pgExternalRequest.completed();

    pgExternalRequestUpdatePort.updateStatus(pgExternalRequest);
  }
}
