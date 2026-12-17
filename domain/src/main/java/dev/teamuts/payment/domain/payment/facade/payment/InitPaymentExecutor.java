package dev.teamuts.payment.domain.payment.facade.payment;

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

          // resolve the payment method to create and process new Payment
          PaymentMethod actualPaymentMethod = getPaymentMethod(order, request);

          // get or create the payment if not exists.
          Payment payment =
              paymentService.getAnyPaymentOrCreateInit(order, actualPaymentMethod, request);

          afterPaymentCreation(order, payment, actualPaymentMethod, request);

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

  private PaymentMethod getPaymentMethod(Order order, PaymentRequest paymentRequest) {
    // If it has only point usage, return Point PaymentMethod
    if (paymentRequest.hasOnlyPointUsage()) {
      return PaymentMethod.point(order.getMemberId());
    }

    // Retrieve PaymentMethod to create and process new Payment
    PaymentMethod paymentMethod =
        paymentMethodService.getActivePaymentMethodById(paymentRequest.getPayMethodId());

    paymentMethod.checkIfBelongsToMember(order.getMemberId());

    return paymentMethod;
  }

  /**
   * processing after the payment creation.
   *
   * @param payment could be newly created or retrieved from the existing payment.
   * @param paymentMethod the actual payment method retrieved from the {@link PaymentRequest} data
   * @param paymentRequest the actual payment request.
   */
  private void afterPaymentCreation(
      Order order, Payment payment, PaymentMethod paymentMethod, PaymentRequest paymentRequest) {
    if (order.isUpdatable() && payment.isUpdatable()) {
      // when the paymentRequest is changed after the payment was created,
      // update the payment with the new paymentRequest and the actual paymentMethod.
      paymentService.updatePaymentIfRequestChanged(payment, paymentMethod, paymentRequest);
    }
  }
}
