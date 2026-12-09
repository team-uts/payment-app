package dev.teamuts.payment.domain.payment.facade;

import dev.teamuts.payment.domain.order.model.Order;
import dev.teamuts.payment.domain.payment.model.Payment;
import dev.teamuts.payment.domain.payment.model.PaymentMethod;
import dev.teamuts.payment.domain.payment.model.Payments;
import dev.teamuts.payment.domain.payment.model.sub.PaymentRequest;
import dev.teamuts.payment.domain.payment.model.sub.PaymentRequests;
import dev.teamuts.payment.domain.payment.service.PaymentMethodService;
import dev.teamuts.payment.domain.payment.service.PaymentService;
import dev.teamuts.payment.domain.point.service.PointService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InitPaymentExecutor {
  private final PaymentService paymentService;
  private final PaymentMethodService paymentMethodService;
  private final PointService pointService;

  /**
   * The reason why trying to retrieve first is to avoid creating duplicate records. This kind of
   * process is for retrying the payment which couldn't be completed due to some issues.<br>
   */
  public Payments getPaymentsOrCreateInit(Order order, PaymentRequests paymentRequests) {
    List<Payment> payments =
        paymentRequests.mapToList(request -> {
          beforePaymentCreation(order, request);

          Payment payment = getPaymentOrCreateInit(order, request);

          afterPaymentCreation(order, payment, request);

          return payment;
        });

    return Payments.of(payments);
  }

  private void beforePaymentCreation(Order order, PaymentRequest request) {
    // If it has any point usage, validate the point status of the member. (Request to Point API)
    if (request.hasPointAmount()) {
      pointService.validatePointUsage(order.getMemberId(), request.getPointAmount());
    }
  }

  /** Create each Payment (INIT) - main payment generation logic */
  private Payment getPaymentOrCreateInit(Order order, PaymentRequest paymentRequest) {
    // Case 1.
    // If it has only point usage, retrieve or create Payment (INIT) with Point PaymentMethod
    if (paymentRequest.hasOnlyPointUsage()) {
      return paymentService.getAnyPaymentOrCreateInit(
          order, PaymentMethod.point(order.getMemberId()), paymentRequest);
    }

    // Case 2.
    // If it is the usual case, retrieve PaymentMethod to create and process new Payment
    PaymentMethod paymentMethod =
        paymentMethodService.getActivePaymentMethodById(paymentRequest.getPayMethodId());

    // Validate PaymentMethod
    paymentMethod.checkIfBelongsToMember(order.getMemberId());

    // Retrieve or Create Payment
    return paymentService.getAnyPaymentOrCreateInit(order, paymentMethod, paymentRequest);
  }

  private void afterPaymentCreation(Order order, Payment payment, PaymentRequest request) {
    if (order.isInit() && payment.isInit()) {
      // when the request is changed after the payment was created,
      // update the payment with the new request
      paymentService.updatePaymentIfRequestChanged(payment, request);
    }
  }
}
