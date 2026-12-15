package dev.teamuts.payment.infra.point.client;

import dev.teamuts.payment.infra.point.response.PointUsageValidationResponse;
import dev.teamuts.shared.domain.constant.Currency;
import dev.teamuts.shared.http.response.ApiCommonResponse;
import java.math.BigDecimal;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange("/v1/point-balances")
public interface PointBalanceHttpClient {
  @GetExchange("/usage/validation")
  ApiCommonResponse<PointUsageValidationResponse> getPointUsageValidation(
      Long memberId, String ownerType, BigDecimal pointAmount, Currency currency);
}
