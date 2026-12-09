package dev.teamuts.payment.domain.payment.service;

import dev.teamuts.payment.domain.event.model.OutboxEvent;
import dev.teamuts.payment.domain.order.model.Order;
import dev.teamuts.payment.domain.payment.constant.PaymentType;
import dev.teamuts.payment.domain.payment.model.Payment;
import dev.teamuts.payment.domain.payment.model.PaymentMethod;
import dev.teamuts.payment.domain.payment.model.PaymentTransactions;
import dev.teamuts.payment.domain.payment.model.Payments;
import dev.teamuts.payment.domain.payment.model.sub.PaymentRequest;
import dev.teamuts.payment.domain.payment.port.persistence.PaymentReaderPort;
import dev.teamuts.payment.domain.payment.port.persistence.PaymentStorePort;
import dev.teamuts.payment.domain.payment.port.persistence.PaymentUpdatePort;
import dev.teamuts.shared.data.annotation.AppTransactional;
import dev.teamuts.shared.domain.model.Point;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {
  private final PaymentReaderPort paymentReaderPort;
  private final PaymentStorePort paymentStorePort;
  private final PaymentUpdatePort paymentUpdatePort;

  @AppTransactional
  public Payment getAnyPaymentOrCreateInit(
      Order order, PaymentMethod paymentMethod, PaymentRequest paymentRequest) {
    return paymentReaderPort
        .retrievePaymentByOrderIdAndServiceType(
            order.getId(), order.getServiceType(), paymentMethod.getMethodType())
        .orElseGet(() ->
            // If the payment doesn't exist, create a new Payment (PROCESSING)
            createInit(
                order,
                paymentMethod,
                paymentRequest.getPointAmount(),
                paymentRequest.getPaymentType()));
  }

  public Payments getPaymentsWithOutboxEvent(Order order) {
    Payments payments = paymentReaderPort.retrieveAllByOrderIdWithOutboxEvent(order.getId());

    // validate all the payment transactions
    payments.forEach(Payment::checkValidOutboxEvent);

    return payments;
  }

  @AppTransactional
  public void integrateTransactions(Payment payment, PaymentTransactions transactions) {
    payment.integrateTransactions(transactions);

    // update payment status
    paymentUpdatePort.updateStatus(payment);
  }

  private Payment createInit(
      Order order, PaymentMethod paymentMethod, Point pointAmount, PaymentType paymentType) {
    Payment newPayment =
        paymentMethod.isPointType()
            ? Payment.initOnlyPoint(order, pointAmount, paymentType)
            : Payment.init(order, paymentMethod, pointAmount, paymentType);

    return paymentStorePort.store(newPayment);
  }

  @AppTransactional
  public void readyForProcess(Payment payment) {
    payment.processing();
    paymentUpdatePort.updateStatus(payment);
  }

  @AppTransactional
  public void linkOutboxEvent(Payment payment, OutboxEvent event) {
    payment.linkOutboxEvent(event);

    paymentUpdatePort.updateOutboxEvent(payment);
  }

  @AppTransactional
  public void updatePaymentIfRequestChanged(Payment payment, PaymentRequest paymentRequest) {
    // If the payment request is the same as the existing payment, no update is needed
    if (paymentRequest.isSameWith(payment)) {
      return;
    }

    payment.updateFromPaymentRequest(paymentRequest);

    paymentUpdatePort.updatePaymentAmountsAndMethod(payment);
  }
}
