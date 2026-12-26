package dev.teamuts.payment.infra.pg.webhook.stripe;

import com.stripe.model.SetupIntent;
import dev.teamuts.payment.infra.pg.constant.StripeWebhookEventType;
import dev.teamuts.payment.infra.pg.dto.StripeWebhookPayload;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class SetupIntentWebhookEventMapper extends StripeWebhookEventMapper<SetupIntent> {
  private static final Set<StripeWebhookEventType> SUPPORTED_EVENT_TYPES =
      Set.of(
          StripeWebhookEventType.SETUP_INTENT_SUCCEEDED,
          StripeWebhookEventType.SETUP_INTENT_SETUP_FAILED);

  @Override
  public boolean supports(StripeWebhookEventType key) {
    return SUPPORTED_EVENT_TYPES.contains(key);
  }

  @Override
  protected StripeWebhookPayload map(SetupIntent setupIntent, StripeWebhookEventType eventType) {
    // retrieve metadata according to the ExtPGOperationType metadata key
    String metadataValue =
        setupIntent.getMetadata().get(eventType.getOperationType().getMetadataKeys().getFirst());

    // TODO: Check whether the card information can be retrieved here from
    //  setupIntent.getPaymentMethodObject()
    return StripeWebhookPayload.builder()
        .userId(metadataValue != null ? Long.parseLong(metadataValue) : null)
        .originObjectId(setupIntent.getId())
        .eventType(eventType)
        .associatedObjectId(setupIntent.getPaymentMethod())
        .build();
  }
}
