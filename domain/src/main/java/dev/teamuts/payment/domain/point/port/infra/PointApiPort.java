package dev.teamuts.payment.domain.point.port.infra;

import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import dev.teamuts.shared.domain.model.Point;
import java.time.ZonedDateTime;

public interface PointApiPort {
  boolean validatePointUsage(Long memberId, Point pointAmount);

  void redeemUserPointsForPayment(PaymentTransaction transaction, ZonedDateTime pgTransactedAt);
}
