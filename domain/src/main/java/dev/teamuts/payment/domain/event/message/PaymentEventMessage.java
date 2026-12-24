package dev.teamuts.payment.domain.event.message;

import dev.teamuts.payment.domain.order.constant.AppServiceType;
import dev.teamuts.payment.domain.order.model.Order;
import dev.teamuts.payment.domain.payment.constant.PaymentMethodType;
import dev.teamuts.payment.domain.payment.constant.PaymentStatus;
import dev.teamuts.payment.domain.payment.constant.PaymentType;
import dev.teamuts.payment.domain.payment.model.Payment;
import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.shared.domain.constant.Currency;
import dev.teamuts.shared.event.BaseEventMessage;
import java.math.BigDecimal;
import java.time.ZonedDateTime;
import lombok.*;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Builder(access = AccessLevel.PRIVATE)
public class PaymentEventMessage extends BaseEventMessage {
  private Long paymentId;
  private Long memberId;
  private Long orderId;
  private String extOrderNum;
  private AppServiceType serviceType;
  private PaymentType paymentType;
  private PaymentStatus paymentStatus;
  private BigDecimal payAmount;
  private BigDecimal pointAmount;
  private Currency currency;
  private PaymentMethodType payMethodType;
  private ExternalPayProviderType extPayProvider;
  private ZonedDateTime payCompletedAt;

  public static PaymentEventMessage of(Order order, Payment payment) {
    return PaymentEventMessage.builder()
        .paymentId(payment.getId())
        .orderId(order.getId())
        .extOrderNum(order.getExtOrderNum())
        .memberId(order.getMemberId())
        .serviceType(order.getServiceType())
        .paymentType(payment.getPaymentType())
        .paymentStatus(payment.getStatus())
        .payAmount(payment.getPayAmount().getValue())
        .pointAmount(payment.getPointAmount().getValue())
        .currency(payment.getCurrency())
        .payMethodType(payment.getPayMethodType())
        .extPayProvider(payment.getExtPayProvider())
        .payCompletedAt(payment.resolvePayCompletedAt(null))
        .build();
  }
}
