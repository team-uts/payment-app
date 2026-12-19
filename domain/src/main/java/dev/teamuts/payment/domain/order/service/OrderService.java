package dev.teamuts.payment.domain.order.service;

import dev.teamuts.payment.domain.order.error.OrderErrorCode;
import dev.teamuts.payment.domain.order.error.OrderException;
import dev.teamuts.payment.domain.order.model.Order;
import dev.teamuts.payment.domain.order.model.OrderRequest;
import dev.teamuts.payment.domain.order.port.persistence.OrderReaderPort;
import dev.teamuts.payment.domain.order.port.persistence.OrderStorePort;
import dev.teamuts.payment.domain.order.port.persistence.OrderUpdatePort;
import dev.teamuts.payment.domain.payment.model.Payments;
import dev.teamuts.shared.data.annotation.AppTransactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {
  private final OrderReaderPort orderReaderPort;
  private final OrderStorePort orderStorePort;
  private final OrderUpdatePort orderUpdatePort;

  @AppTransactional
  public Order getOrderOrCreateInit(Long memberId, OrderRequest orderRequest) {
    Order order =
        orderReaderPort
            .retrieveOrNullByUnique(orderRequest.getExternalOrderKey())
            .orElseGet(() -> {
              Order newOrder = Order.init(memberId, orderRequest);

              return orderStorePort.store(newOrder);
            });

    if (order.isNotTheSameMember(memberId)) {
      throw OrderException.of(OrderErrorCode.MEMBER_MISMATCH, order.getExtOrderNum(), memberId);
    }

    return order;
  }

  @AppTransactional
  public void prepareForPayment(Order order) {
    // only when the order is in INIT status
    if (order.isNotInit()) {
      return;
    }

    order.created();

    orderUpdatePort.updateStatus(order);
  }

  @AppTransactional
  public void applyPaymentResults(Order order, Payments payments) {
    // update order status based on the payment status
    order.applyNewPayments(payments);

    orderUpdatePort.updateStatus(order);
  }

  @AppTransactional
  public void updateWithOrderRequest(Order order, OrderRequest orderRequest) {
    if (order.cannotUpdateOrder()) {
      return;
    }

    order.updateIfChanged(orderRequest);

    orderUpdatePort.updateStatusAndAmount(order);
  }
}
