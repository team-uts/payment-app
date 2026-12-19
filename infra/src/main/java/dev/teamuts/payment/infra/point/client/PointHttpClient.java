package dev.teamuts.payment.infra.point.client;

import dev.teamuts.payment.infra.point.request.PointRedeemRequest;
import dev.teamuts.payment.infra.point.response.PointRedeemedCompleteResponse;
import dev.teamuts.shared.http.response.ApiCommonResponse;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.HttpExchange;
import org.springframework.web.service.annotation.PostExchange;

@HttpExchange("/v1/points")
public interface PointHttpClient {
  @PostExchange("/redeem")
  ApiCommonResponse<PointRedeemedCompleteResponse> redeemPoints(
      @RequestBody PointRedeemRequest request);
}
