package dev.teamuts.payment.infra.pg.dto;

import dev.teamuts.payment.domain.pg.constant.PgWebhookEventStatus;
import dev.teamuts.payment.domain.pg.model.PgExternalRequest;
import dev.teamuts.payment.domain.pg.port.infra.spec.PgWebhookPayloadParsable;
import dev.teamuts.payment.infra.pg.constant.StripeWebhookEventType;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class StripeWebhookPayload implements PgWebhookPayloadParsable {
  private Long userId;

  /** associated to {@link PgExternalRequest#getPgRequestId()} */
  private String originObjectId;

  private StripeWebhookEventType eventType;

  /** Stripe PaymentMethod ID, Payment ID, ... */
  private String associatedObjectId;

  @Override
  public Long getMemberId() {
    return userId;
  }

  @Override
  public String getPgRequestId() {
    return originObjectId;
  }

  @Override
  public String getPgProviderToken() {
    return associatedObjectId;
  }

  @Override
  public String getPgOperationName() {
    return eventType.getPgOperationName();
  }

  @Override
  public String getPgBaseOperationName() {
    return eventType.getBaseOperationType().name();
  }

  @Override
  public String getPgDetailedMessage() {
    return eventType.getEventTypeName();
  }

  @Override
  public PgWebhookEventStatus getWebhookEventStatus() {
    return eventType.getStatus();
  }
}
