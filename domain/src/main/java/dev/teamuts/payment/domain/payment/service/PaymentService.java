package dev.teamuts.payment.domain.payment.service;

import dev.teamuts.payment.domain.event.model.OutboxEvent;
import dev.teamuts.payment.domain.order.model.Order;
import dev.teamuts.payment.domain.payment.model.Payment;
import dev.teamuts.payment.domain.payment.model.PaymentMethod;
import dev.teamuts.payment.domain.payment.model.PaymentTransactions;
import dev.teamuts.payment.domain.payment.model.Payments;
import dev.teamuts.payment.domain.payment.model.sub.PaymentRequest;
import dev.teamuts.payment.domain.payment.port.persistence.PaymentReaderPort;
import dev.teamuts.payment.domain.payment.port.persistence.PaymentStorePort;
import dev.teamuts.payment.domain.payment.port.persistence.PaymentUpdatePort;
import dev.teamuts.shared.data.annotation.AppTransactional;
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
        // retrieve the payment by orderId, serviceType, and paymentType
        .retrievePaymentByOrderIdAndServiceTypeAndPaymentType(
            order.getId(), order.getServiceType(), paymentRequest.getPaymentType())
        .orElseGet(() -> {
          // If the payment doesn't exist, create a new Payment (PROCESSING)
          Payment newPayment =
              paymentMethod.isPointType()
                  ? Payment.initOnlyPoint(order, paymentRequest)
                  : Payment.initPay(order, paymentMethod, paymentRequest);

          return paymentStorePort.store(newPayment);
        });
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
  public void updatePaymentIfRequestChanged(
      Payment payment, PaymentMethod paymentMethod, PaymentRequest paymentRequest) {
    // If the payment request is the same as the existing payment, no update is needed
    if (paymentRequest.isSameWith(payment)) {
      return;
    }

    payment.updateFromPaymentRequest(paymentRequest, paymentMethod);

    paymentUpdatePort.updatePaymentAmountsAndMethod(payment);
  }

  private Payment createInit(
      Order order, PaymentMethod paymentMethod, PaymentRequest paymentRequest) {
    Payment newPayment =
        paymentMethod.isPointType()
            ? Payment.initOnlyPoint(order, paymentRequest)
            : Payment.initPay(order, paymentMethod, paymentRequest);

    return paymentStorePort.store(newPayment);
  }
}
