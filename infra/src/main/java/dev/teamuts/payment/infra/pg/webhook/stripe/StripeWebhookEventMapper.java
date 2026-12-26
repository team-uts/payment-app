package dev.teamuts.payment.infra.pg.webhook.stripe;

import com.stripe.model.Event;
import com.stripe.model.StripeObject;
import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.infra.common.error.InfraErrorCode;
import dev.teamuts.payment.infra.common.error.InfraException;
import dev.teamuts.payment.infra.pg.constant.StripeWebhookEventType;
import dev.teamuts.payment.infra.pg.dto.StripeWebhookPayload;
import dev.teamuts.shared.utils.provider.ProviderService;
import java.util.Objects;
import org.springframework.core.ResolvableType;

public abstract class StripeWebhookEventMapper<T extends StripeObject>
    implements ProviderService<StripeWebhookEventType> {
  private final Class<T> objectType;

  @SuppressWarnings("unchecked")
  protected StripeWebhookEventMapper() {
    this.objectType =
        (Class<T>)
            Objects.requireNonNull(
                ResolvableType.forClass(getClass())
                    .as(StripeWebhookEventMapper.class)
                    .getGeneric(0)
                    .resolve(),
                "Cannot resolve Stripe webhook object type");
  }

  public final StripeWebhookPayload convert(Event event, StripeWebhookEventType eventType) {
    T object =
        event
            .getDataObjectDeserializer()
            .getObject()
            .filter(objectType::isInstance)
            .map(objectType::cast)
            .orElseThrow(() ->
                InfraException.of(
                    InfraErrorCode.PG_WEBHOOK_DESERIALIZATION_FAILED,
                    "[%s] Webhook event deserialization failed"
                        .formatted(ExternalPayProviderType.STRIPE)));

    return map(object, eventType);
  }

  protected abstract StripeWebhookPayload map(T object, StripeWebhookEventType eventType);
}
