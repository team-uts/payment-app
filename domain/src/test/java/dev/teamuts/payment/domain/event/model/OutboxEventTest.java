package dev.teamuts.payment.domain.event.model;

import static org.assertj.core.api.Assertions.assertThat;

import dev.teamuts.payment.domain.event.constant.EventType;
import dev.teamuts.payment.domain.event.constant.OutboxEventStatus;
import dev.teamuts.payment.domain.event.message.PaymentEventMessage;
import dev.teamuts.payment.domain.order.OrderFixtureFactory;
import dev.teamuts.payment.domain.order.constant.OrderStatus;
import dev.teamuts.payment.domain.order.model.Order;
import dev.teamuts.payment.domain.payment.constant.PaymentStatus;
import dev.teamuts.payment.domain.payment.factory.PaymentFixtureFactory;
import dev.teamuts.payment.domain.payment.model.Payment;
import dev.teamuts.shared.data.AppObjectMapperConfig;
import dev.teamuts.shared.domain.constant.ModelSourceType;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

class OutboxEventTest {
  @Test
  void testOutboxEventCreation() {
    BigDecimal payAmount = new BigDecimal("100.00");
    BigDecimal pointAmount = new BigDecimal("20.00");
    Order order = OrderFixtureFactory.createSingle(OrderStatus.CONFIRMED);
    Payment payment =
        PaymentFixtureFactory.createSingle(
            order.getId(), order.getMemberId(), PaymentStatus.COMPLETED, payAmount, pointAmount);
    ZonedDateTime pgCompletedAt = ZonedDateTime.parse("2026-01-15T03:04:05Z");
    payment.markPgCompletedAt(pgCompletedAt);

    OutboxEvent result = OutboxEvent.init(PaymentEventMessage.of(order, payment));

    assertThat(result.getId()).isNull();
    assertThat(result.getSourceType()).isEqualTo(ModelSourceType.LOGIC);
    assertThat(result.getEventType()).isEqualTo(EventType.PAYMENT_COMPLETED);
    assertThat(result.getStatus()).isEqualTo(OutboxEventStatus.INIT);

    JsonNode payload = AppObjectMapperConfig.baseObjectMapper().readTree(result.getPayload());
    assertThat(payload.path("payment_id").asLong()).isEqualTo(payment.getId());
    assertThat(payload.path("order_id").asLong()).isEqualTo(order.getId());
    assertThat(payload.path("ext_order_num").asString()).isEqualTo(order.getExtOrderNum());
    assertThat(payload.path("member_id").asLong()).isEqualTo(order.getMemberId());
    assertThat(payload.path("service_type").asString()).isEqualTo(order.getServiceType().name());
    assertThat(payload.path("payment_type").asString()).isEqualTo(payment.getPaymentType().name());
    assertThat(payload.path("payment_status").asString()).isEqualTo(PaymentStatus.COMPLETED.name());
    assertThat(payload.path("pay_amount").decimalValue()).isEqualByComparingTo(payAmount);
    assertThat(payload.path("point_amount").decimalValue()).isEqualByComparingTo(pointAmount);
    assertThat(payload.path("currency").asString()).isEqualTo(payment.getCurrency().name());
    assertThat(payload.has("pay_method_id")).isFalse();
    assertThat(payload.path("pay_method_type").asString())
        .isEqualTo(payment.getPayMethodType().name());
    assertThat(payload.has("pg_provider")).isFalse();
    assertThat(payload.path("ext_pay_provider").asString())
        .isEqualTo(payment.getExtPayProvider().name());
    assertThat(ZonedDateTime.parse(payload.path("pay_completed_at").asString()))
        .isEqualTo(pgCompletedAt);
    assertThat(payload.has("transaction")).isFalse();
  }

  @Test
  void copyPreservesPersistedEvent() {
    long id = 42L;
    OutboxEvent event =
        OutboxEvent.fromDatabase(id, EventType.PAYMENT_COMPLETED, "{}", OutboxEventStatus.INIT);

    OutboxEvent copy = event.copy();

    assertThat(copy).isNotSameAs(event);
    assertThat(copy.getId()).isEqualTo(id);
    assertThat(copy.getSourceType()).isEqualTo(ModelSourceType.DATABASE);
    assertThat(copy.getEventType()).isEqualTo(event.getEventType());
    assertThat(copy.getPayload()).isEqualTo(event.getPayload());
    assertThat(copy.getStatus()).isEqualTo(OutboxEventStatus.INIT);

    copy.processed();

    assertThat(copy.getStatus()).isEqualTo(OutboxEventStatus.PROCESSED);
    assertThat(event.getStatus()).isEqualTo(OutboxEventStatus.INIT);
  }
}
