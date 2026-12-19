package dev.teamuts.payment.domain.pg.dto.infra;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.constant.PgRequestType;
import dev.teamuts.payment.domain.pg.constant.PgWebhookEventStatus;
import dev.teamuts.payment.domain.pg.port.infra.spec.PgWebhookPayloadParsable;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(access = AccessLevel.PRIVATE)
public class ExtPgWebhookEventDto {
  private ExternalPayProviderType extPayProvider;
  private PgRequestType requestType;
  private Long memberId;
  private String pgRequestId;
  private String pgProviderToken; // e.g., PaymentMethod ID in SetupIntent
  private String pgOperationName;
  private String pgBaseOperationName;
  private String pgDetailedMessage;
  private PgWebhookEventStatus status;

  public static ExtPgWebhookEventDto of(
      ExternalPayProviderType extPayProvider,
      PgRequestType requestType,
      PgWebhookPayloadParsable payload) {
    return ExtPgWebhookEventDto.builder()
        .extPayProvider(extPayProvider)
        .requestType(requestType)
        .memberId(payload.getMemberId())
        .pgRequestId(payload.getPgRequestId()) // e.g., SetupIntent, PaymentIntent ID
        .pgProviderToken(payload.getPgProviderToken()) // e.g., Stripe PaymentMethod ID
        .pgOperationName(payload.getPgOperationName())
        .pgBaseOperationName(payload.getPgBaseOperationName())
        .pgDetailedMessage(payload.getPgDetailedMessage()) // e.g., setup_intent.succeeded, ...
        .status(payload.getWebhookEventStatus())
        .build();
  }

  public boolean isNotSucceeded() {
    return this.status != PgWebhookEventStatus.SUCCEEDED;
  }

  public String getBaseInfoForLog() {
    return "extPayProvider: %s / pgRequestId: %s / pgOperationName: %s / pgDetailedMessage: %s"
        .formatted(
            this.extPayProvider, this.pgRequestId, this.pgOperationName, this.pgDetailedMessage);
  }
}
