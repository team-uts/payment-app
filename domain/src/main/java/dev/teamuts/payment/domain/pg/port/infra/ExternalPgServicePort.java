package dev.teamuts.payment.domain.pg.port.infra;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.constant.PGRequestType;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPGAccountDto;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPGPaymentMethodDto;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPGPaymentMethodOperationDto;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgWebhookEventDto;
import dev.teamuts.payment.domain.pg.model.PgAccount;
import dev.teamuts.shared.utils.provider.ProviderService;

public interface ExternalPgServicePort extends ProviderService<ExternalPayProviderType> {
  // Account (Customer)
  ExtPGAccountDto createNewAccount(Long memberId, String email);

  // Payment Method
  ExtPGPaymentMethodOperationDto setupPaymentMethodRequest(PgAccount pgAccount);

  ExtPGPaymentMethodDto retrievePGPaymentMethod(PgAccount pgAccount, String pgPaymentMethodId);

  // Webhook
  String getWebhookHeaderName();

  ExtPgWebhookEventDto parseWebhookEvent(PGRequestType requestType, String payload, String secret);
}
