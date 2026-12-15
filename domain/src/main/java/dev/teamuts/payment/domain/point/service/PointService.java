package dev.teamuts.payment.domain.point.service;

import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import dev.teamuts.payment.domain.point.error.PointErrorCode;
import dev.teamuts.payment.domain.point.error.PointException;
import dev.teamuts.payment.domain.point.port.infra.PointApiPort;
import dev.teamuts.shared.domain.model.Point;
import java.time.ZonedDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PointService {
  private final PointApiPort pointApiPort;

  public void validatePointUsage(Long memberId, Point pointAmount) {
    if (pointApiPort.validatePointUsage(memberId, pointAmount)) {
      return;
    }

    throw PointException.of(PointErrorCode.NOT_AVAILABLE_POINT_USAGE, memberId, pointAmount);
  }

  public void redeemPointsForPayment(PaymentTransaction transaction, ZonedDateTime pgTransactedAt) {
    if (transaction.isNotPointPay()) {
      return;
    }

    pointApiPort.redeemUserPointsForPayment(transaction, pgTransactedAt);
  }
}
