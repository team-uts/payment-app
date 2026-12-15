package dev.teamuts.payment.domain.payment.port.persistence;

import dev.teamuts.payment.domain.order.constant.AppServiceType;
import dev.teamuts.payment.domain.payment.constant.PaymentType;
import dev.teamuts.payment.domain.payment.model.Payment;
import dev.teamuts.payment.domain.payment.model.Payments;
import java.util.Optional;

public interface PaymentReaderPort {
  Optional<Payment> retrieveOrNullByOrderIdAndServiceTypeAndPaymentType(
      Long orderId, AppServiceType serviceType, PaymentType paymentType);

  Payments retrieveAllByOrderIdWithOutboxEvent(Long orderId);

  Payment retrieveByIdWithLock(Long paymentId);

  Payment retrieveById(Long paymentId);
}
