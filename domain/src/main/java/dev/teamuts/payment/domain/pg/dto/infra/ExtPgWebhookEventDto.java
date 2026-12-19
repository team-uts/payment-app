package dev.teamuts.payment.domain.pg.dto.infra;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.constant.PGRequestType;
import dev.teamuts.payment.domain.pg.constant.PGWebhookEventStatus;
import dev.teamuts.payment.domain.pg.port.infra.spec.PGWebhookPayloadParsable;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(access = AccessLevel.PRIVATE)
public class ExtPgWebhookEventDto {
  private ExternalPayProviderType extProvider;
  private PGRequestType requestType;
  private Long memberId;
  private String pgRequestId;
  private String pgProviderToken; // e.g., PaymentMethod ID in SetupIntent
  private String pgOperationName;
  private String pgBaseOperationName;
  private String pgDetailedMessage;
  private PGWebhookEventStatus status;

  public static ExtPgWebhookEventDto of(
      ExternalPayProviderType extProvider,
      PGRequestType requestType,
      PGWebhookPayloadParsable payload) {
    return ExtPgWebhookEventDto.builder()
        .extProvider(extProvider)
        .requestType(requestType)
        .memberId(payload.getMemberId())
        .pgRequestId(payload.getPGRequestId()) // e.g., SetupIntent, PaymentIntent ID
        .pgProviderToken(payload.getPGProviderToken()) // e.g., Stripe PaymentMethod ID
        .pgOperationName(payload.getPGOperationName())
        .pgBaseOperationName(payload.getPGBaseOperationName())
        .pgDetailedMessage(payload.getPGDetailedMessage()) // e.g., setup_intent.succeeded, ...
        .status(payload.getWebhookEventStatus())
        .build();
  }

  public boolean isNotSucceeded() {
    return this.status != PGWebhookEventStatus.SUCCEEDED;
  }

  public String getBaseInfoForLog() {
    return "extPayProvider: %s / pgRequestId: %s / pgOperationName: %s / pgDetailedMessage: %s"
        .formatted(
            this.extProvider, this.pgRequestId, this.pgOperationName, this.pgDetailedMessage);
  }
}
