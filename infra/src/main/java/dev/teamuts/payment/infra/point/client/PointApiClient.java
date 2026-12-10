package dev.teamuts.payment.infra.point.client;

import dev.teamuts.payment.infra.point.response.PointUsageValidationResponse;
import dev.teamuts.shared.domain.model.Point;
import dev.teamuts.shared.http.response.ApiCommonResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class PointApiClient {
  private final RestClient pointRestClient;

  public PointUsageValidationResponse getPointUsageValidation(Long memberId, Point pointAmount) {
    ApiCommonResponse<PointUsageValidationResponse> response =
        pointRestClient
            .get()
            .uri(uriBuilder ->
                uriBuilder
                    .path("/v1/point-balances/usage/validation")
                    .queryParam("memberId", memberId)
                    .queryParam("ownerType", "USER")
                    .queryParam("pointAmount", pointAmount.getValue())
                    .queryParam("currency", pointAmount.getCurrency())
                    .build())
            .retrieve()
            .body(new ParameterizedTypeReference<>() {});

    if (response == null || response.getData() == null) {
      throw new IllegalStateException("Failed to retrieve point usage validation");
    }

    return response.getData();
  }
}
