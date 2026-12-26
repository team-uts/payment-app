package dev.teamuts.payment.domain.pg.dto.infra;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.constant.PgRequestType;
import dev.teamuts.payment.domain.pg.constant.PgWebhookEventStatus;
import dev.teamuts.payment.domain.pg.port.infra.spec.PgWebhookPayloadParsable;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

@Getter
@Builder(access = AccessLevel.PRIVATE)
public class ExtPgWebhookEventDto {
  private ExternalPayProviderType extPayProvider;
  private PgRequestType requestType;
  private Long memberId;
  private String originObjectId;
  private String associatedObjectId; // e.g., PaymentMethod ID in SetupIntent
  private String pgOperationName;
  private String pgBaseOperationName;
  private String pgDetailedMessage;
  private PgWebhookEventStatus status;
  @Nullable private Long paymentId; // Optional, only for payment-related events

  public static ExtPgWebhookEventDto of(
      ExternalPayProviderType extPayProvider,
      PgRequestType requestType,
      PgWebhookPayloadParsable payload) {
    return ExtPgWebhookEventDto.builder()
        .extPayProvider(extPayProvider)
        .requestType(requestType)
        .memberId(payload.getMemberId())
        .originObjectId(payload.getOriginObjectId()) // e.g., SetupIntent, PaymentIntent ID
        .associatedObjectId(payload.getAssociatedObjectId()) // e.g., Stripe PaymentMethod ID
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
    return "extPayProvider: %s / originObjectId: %s / pgOperationName: %s / pgDetailedMessage: %s"
        .formatted(
            this.extPayProvider, this.originObjectId, this.pgOperationName, this.pgDetailedMessage);
  }
}
