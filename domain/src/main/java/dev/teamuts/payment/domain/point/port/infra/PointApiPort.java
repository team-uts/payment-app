package dev.teamuts.payment.domain.point.port.infra;

import dev.teamuts.shared.domain.model.Point;

public interface PointApiPort {
  boolean validatePointUsage(Long memberId, Point pointAmount);
}
