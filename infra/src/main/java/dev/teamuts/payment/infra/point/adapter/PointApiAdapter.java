package dev.teamuts.payment.infra.point.adapter;

import dev.teamuts.payment.domain.point.port.infra.PointApiPort;
import dev.teamuts.payment.infra.point.client.PointApiClient;
import dev.teamuts.payment.infra.point.response.PointUsageValidationResponse;
import dev.teamuts.shared.domain.annotation.InfraAdapter;
import dev.teamuts.shared.domain.model.Point;
import lombok.RequiredArgsConstructor;

@InfraAdapter
@RequiredArgsConstructor
public class PointApiAdapter implements PointApiPort {
  private final PointApiClient pointApiClient;

  @Override
  public boolean validatePointUsage(Long memberId, Point pointAmount) {
    PointUsageValidationResponse result =
        pointApiClient.getPointUsageValidation(memberId, pointAmount);

    return result.canUse();
  }
}
