package dev.teamuts.payment.domain.payment.port.persistence;

import dev.teamuts.payment.domain.payment.model.Payment;

public interface PaymentUpdatePort {
  void updateStatus(Payment payment);

  void updateOutboxEvent(Payment payment);

  void updatePaymentAmountsAndMethod(Payment payment);

  void updatePgCompletedAt(Payment payment);
}
