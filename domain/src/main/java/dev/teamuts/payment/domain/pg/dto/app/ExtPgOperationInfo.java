package dev.teamuts.payment.domain.pg.dto.app;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.model.PgExternalRequest;

public class ExtPgOperationInfo {
  public record SetupPaymentMethodInfo(
      Long memberId, ExternalPayProviderType extPayProvider, String providerToken) {
    public static SetupPaymentMethodInfo of(PgExternalRequest pgExternalRequest) {
      return new SetupPaymentMethodInfo(
          pgExternalRequest.getMemberId(),
          pgExternalRequest.getPgProvider(),
          pgExternalRequest.getProviderSecret());
    }
  }
}
