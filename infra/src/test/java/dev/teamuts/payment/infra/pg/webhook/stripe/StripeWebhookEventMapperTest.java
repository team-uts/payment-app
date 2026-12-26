package dev.teamuts.payment.infra.pg.webhook.stripe;

import static dev.teamuts.payment.infra.pg.constant.StripeWebhookEventType.*;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.PaymentIntent;
import com.stripe.model.SetupIntent;
import com.stripe.model.StripeObject;
import dev.teamuts.payment.infra.common.error.InfraException;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class StripeWebhookEventMapperTest {
  @Test
  void mapsPaymentIntent() {
    PaymentIntent intent = new PaymentIntent();
    intent.setId("pi_1");
    intent.setMetadata(Map.of("user_id", "17", "payment_id", "123", "order_id", "456"));
    intent.setPaymentMethod("pm_1");

    var payload =
        new PaymentIntentWebhookEventMapper().convert(event(intent), PAYMENT_INTENT_SUCCEEDED);

    assertThat(payload.getEventType()).isEqualTo(PAYMENT_INTENT_SUCCEEDED);
    assertThat(payload.getMemberId()).isEqualTo(17L);
    assertThat(payload.getOriginObjectId()).isEqualTo("pi_1");
    assertThat(payload.getAssociatedObjectId()).isEqualTo("123");
  }

  @Test
  void mapsSetupIntentWithMemberId() {
    SetupIntent intent = new SetupIntent();
    intent.setId("seti_1");
    intent.setMetadata(Map.of("user_id", "42"));
    intent.setPaymentMethod("pm_2");

    var payload =
        new SetupIntentWebhookEventMapper().convert(event(intent), SETUP_INTENT_SUCCEEDED);

    assertThat(payload.getMemberId()).isEqualTo(42L);
    assertThat(payload.getOriginObjectId()).isEqualTo("seti_1");
    assertThat(payload.getAssociatedObjectId()).isEqualTo("pm_2");
  }

  @Test
  void rejectsMissingOrUnexpectedObjects() {
    var mapper = new PaymentIntentWebhookEventMapper();
    assertThatThrownBy(() -> mapper.convert(event(null), PAYMENT_INTENT_SUCCEEDED))
        .isInstanceOf(InfraException.class);
    assertThatThrownBy(() -> mapper.convert(event(new SetupIntent()), PAYMENT_INTENT_SUCCEEDED))
        .isInstanceOf(InfraException.class);
  }

  private Event event(StripeObject object) {
    Event event = mock(Event.class);
    var deserializer = mock(EventDataObjectDeserializer.class);
    when(event.getDataObjectDeserializer()).thenReturn(deserializer);
    when(deserializer.getObject()).thenReturn(Optional.ofNullable(object));
    return event;
  }
}
