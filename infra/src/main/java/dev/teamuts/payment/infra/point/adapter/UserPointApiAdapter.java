package dev.teamuts.payment.infra.point.adapter;

import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import dev.teamuts.payment.domain.point.port.infra.PointApiPort;
import dev.teamuts.payment.infra.common.error.InfraException;
import dev.teamuts.payment.infra.common.helper.ApiResponseExecutor;
import dev.teamuts.payment.infra.point.client.PointBalanceHttpClient;
import dev.teamuts.payment.infra.point.client.PointHttpClient;
import dev.teamuts.payment.infra.point.request.PointRedeemRequest;
import dev.teamuts.payment.infra.point.response.PointRedeemedCompleteResponse;
import dev.teamuts.payment.infra.point.response.PointUsageValidationResponse;
import dev.teamuts.shared.domain.annotation.InfraAdapter;
import dev.teamuts.shared.domain.model.Point;
import java.time.ZonedDateTime;
import lombok.RequiredArgsConstructor;

@InfraAdapter
@RequiredArgsConstructor
public class UserPointApiAdapter implements PointApiPort {
  private final PointBalanceHttpClient pointBalanceHttpClient;
  private final PointHttpClient pointHttpClient;
  private final ApiResponseExecutor apiResponseExecutor;

  @Override
  public boolean validatePointUsage(Long memberId, Point pointAmount) {
    PointUsageValidationResponse response =
        apiResponseExecutor.execute(() ->
            pointBalanceHttpClient.getPointUsageValidation(
                memberId, "USER", pointAmount.getValue(), pointAmount.getCurrency()));

    return response.canUse();
  }

  @Override
  public void redeemUserPointsForPayment(
      PaymentTransaction transaction, ZonedDateTime pgTransactedAt) {
    try {
      PointRedeemedCompleteResponse response =
          apiResponseExecutor.execute(() ->
              pointHttpClient.redeemPoints(
                  PointRedeemRequest.userBalance(transaction, pgTransactedAt)));

    } catch (InfraException e) {

    } catch (Exception e) {

    }
  }
}
