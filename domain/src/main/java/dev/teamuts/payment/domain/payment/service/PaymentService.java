package dev.teamuts.payment.domain.payment.service;

import dev.teamuts.payment.domain.event.model.OutboxEvent;
import dev.teamuts.payment.domain.order.model.Order;
import dev.teamuts.payment.domain.payment.model.*;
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

  public Payment getPayment(Long id) {
    return paymentReaderPort.retrieveById(id);
  }

  @AppTransactional
  public Payment getAnyPaymentOrCreateInit(
      Order order, PaymentMethod paymentMethod, PaymentRequest paymentRequest) {
    return paymentReaderPort
        // retrieve the payment by orderId, serviceType, and paymentType
        .retrieveOrNullByOrderIdAndServiceTypeAndPaymentType(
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
  public void readyForProcessing(Payment payment) {
    if (payment.isNotInit()) {
      return;
    }

    payment.ready();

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
    if (payment.isNotUpdatable() || paymentRequest.isSameWith(payment)) {
      return;
    }

    payment.updateFromPaymentRequest(paymentRequest, paymentMethod);

    paymentUpdatePort.updatePaymentAmountsAndMethod(payment);
  }

  @AppTransactional
  public void recordPgCompletedTimeWithTransaction(PaymentTransaction transaction) {
    if (transaction.isNotPgPay() || transaction.notMarkedCompleted()) {
      return;
    }

    Payment payment = paymentReaderPort.retrieveByIdWithLock(transaction.getPaymentId());

    payment.markPgCompletedAt(transaction.getExtPayCompletedAt());

    paymentUpdatePort.updatePgCompletedAt(payment);
  }
}
