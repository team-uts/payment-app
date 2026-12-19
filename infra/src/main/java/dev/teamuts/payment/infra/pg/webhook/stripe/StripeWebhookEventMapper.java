package dev.teamuts.payment.infra.pg.webhook.stripe;

import com.stripe.model.Event;
import com.stripe.model.StripeObject;
import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.infra.common.error.InfraErrorCode;
import dev.teamuts.payment.infra.common.error.InfraException;
import dev.teamuts.payment.infra.pg.constant.StripeWebhookEventType;
import dev.teamuts.payment.infra.pg.dto.StripeWebhookPayload;
import dev.teamuts.shared.utils.provider.ProviderService;

public abstract class StripeWebhookEventMapper implements ProviderService<StripeWebhookEventType> {
  public abstract StripeWebhookPayload convert(Event event);

  // Deserialize the event data to a StripeObject
  protected StripeObject deserializeEvent(Event event) {
    return event
        .getDataObjectDeserializer()
        .getObject()
        .orElseThrow(() ->
            InfraException.of(
                InfraErrorCode.PG_WEBHOOK_DESERIALIZATION_FAILED,
                "[%s] Webhook event deserialization failed"
                    .formatted(ExternalPayProviderType.STRIPE)));
  }
}
