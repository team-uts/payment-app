package dev.teamuts.payment.domain.order.facade;

import dev.teamuts.payment.domain.event.message.PaymentEventMessage;
import dev.teamuts.payment.domain.event.model.OutboxEvent;
import dev.teamuts.payment.domain.event.service.OutboxEventService;
import dev.teamuts.payment.domain.order.model.Order;
import dev.teamuts.payment.domain.order.model.OrderRequest;
import dev.teamuts.payment.domain.order.service.OrderService;
import dev.teamuts.payment.domain.payment.model.Payments;
import dev.teamuts.payment.domain.payment.service.PaymentService;
import dev.teamuts.shared.data.annotation.AppTransactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderFacade {
  private final OrderService orderService;
  private final PaymentService paymentService;
  private final OutboxEventService outboxEventService;

  @AppTransactional
  public Order prepareOrderForPayment(Long memberId, OrderRequest orderRequest) {
    Order order = orderService.getOrderOrCreateInit(memberId, orderRequest);

    // update the order amounts based on the order request.
    orderService.updateWithOrderRequest(order, orderRequest);

    return order;
  }

  @AppTransactional
  public void finalizePayOrder(Order order, Payments payments) {
    // apply the payment results to the order and update its status
    orderService.applyPaymentResults(order, payments);

    // if the order is in invalid status to publish the pay order event, stop this process (return).
    if (order.cannotPublishPayEvent()) {
      return;
    }

    // ready for publishing outbox events for each payment
    payments.forEach(payment -> {
      // create init outbox event
      OutboxEvent storedEvent =
          outboxEventService.createInitEvent(PaymentEventMessage.of(order, payment));

      // link outbox event to payment
      paymentService.linkOutboxEvent(payment, storedEvent);
    });
  }
}
