package dev.teamuts.payment.domain.pg.dto.app;

import dev.teamuts.payment.domain.pg.constant.ExternalProviderType;
import dev.teamuts.payment.domain.pg.model.PGExternalRequest;

public class ExtPGOperationInfo {
  public record SetupPaymentMethodInfo(
      Long memberId, ExternalProviderType extProvider, String providerToken) {
    public static SetupPaymentMethodInfo of(PGExternalRequest pgExternalRequest) {
      return new SetupPaymentMethodInfo(
          pgExternalRequest.getMemberId(),
          pgExternalRequest.getPgProvider(),
          pgExternalRequest.getProviderSecret());
    }
  }
}
