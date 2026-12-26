package dev.teamuts.payment.infra.pg.webhook.stripe;

import com.stripe.model.PaymentIntent;
import dev.teamuts.payment.infra.pg.constant.StripeWebhookEventType;
import dev.teamuts.payment.infra.pg.dto.StripeWebhookPayload;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class PaymentIntentWebhookEventMapper extends StripeWebhookEventMapper<PaymentIntent> {
  private static final Set<StripeWebhookEventType> SUPPORTED_EVENT_TYPES =
      Set.of(StripeWebhookEventType.PAYMENT_INTENT_SUCCEEDED);

  @Override
  public boolean supports(StripeWebhookEventType key) {
    return SUPPORTED_EVENT_TYPES.contains(key);
  }

  @Override
  protected StripeWebhookPayload map(
      PaymentIntent paymentIntent, StripeWebhookEventType eventType) {
    String userId =
        paymentIntent.getMetadata().get(eventType.getOperationType().getMetadataKeys().getFirst());
    String paymentId =
        paymentIntent.getMetadata().get(eventType.getOperationType().getMetadataKeys().get(1));

    return StripeWebhookPayload.builder()
        .userId(userId != null ? Long.parseLong(userId) : null)
        .originObjectId(paymentIntent.getId())
        .eventType(eventType)
        .associatedObjectId(paymentId)
        .build();
  }
}
