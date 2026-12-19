package dev.teamuts.payment.domain.pg.port.infra;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.constant.PgRequestType;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgAccountDto;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgPaymentMethodDto;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgPaymentMethodOperationDto;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgWebhookEventDto;
import dev.teamuts.payment.domain.pg.model.PgAccount;
import dev.teamuts.shared.utils.provider.ProviderService;

public interface ExternalPgServicePort extends ProviderService<ExternalPayProviderType> {
  // Account (Customer)
  ExtPgAccountDto createNewAccount(Long memberId, String email);

  // Payment Method
  ExtPgPaymentMethodOperationDto setupPaymentMethodRequest(PgAccount pgAccount);

  ExtPgPaymentMethodDto retrievePgPaymentMethod(PgAccount pgAccount, String pgPaymentMethodId);

  // Webhook
  String getWebhookHeaderName();

  ExtPgWebhookEventDto parseWebhookEvent(PgRequestType requestType, String payload, String secret);
}
