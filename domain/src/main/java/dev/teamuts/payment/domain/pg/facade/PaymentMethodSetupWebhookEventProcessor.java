package dev.teamuts.payment.domain.pg.facade;

import dev.teamuts.payment.domain.payment.facade.PaymentMethodFacade;
import dev.teamuts.payment.domain.payment.model.PaymentMethod;
import dev.teamuts.payment.domain.payment.service.PaymentMethodService;
import dev.teamuts.payment.domain.pg.constant.PGRequestType;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPGPaymentMethodDto;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgWebhookEventDto;
import dev.teamuts.payment.domain.pg.model.PgAccount;
import dev.teamuts.payment.domain.pg.service.ExtPGServiceProvider;
import dev.teamuts.payment.domain.pg.service.PgAccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentMethodSetupWebhookEventProcessor extends AbstractPGWebhookEventProcessor {
  private final ExtPGServiceProvider pgServiceProvider;
  private final PaymentMethodFacade paymentMethodFacade;
  private final PaymentMethodService paymentMethodService;
  private final PgAccountService pgAccountService;

  @Override
  public boolean supports(PGRequestType key) {
    return key == PGRequestType.PAYMENT_METHOD_SETUP;
  }

  @Override
  protected boolean checkAlreadyProcessed(ExtPgWebhookEventDto event) {
    // If the payment method is already registered, we can skip processing this event
    return paymentMethodService.isAlreadyPaymentMethodRegistered(
        event.getMemberId(), event.getPgProviderToken(), event.getExtProvider());
  }

  /**
   * Processes a payment method setup event.
   *
   * @param event Webhook Event from Payment Gateway. {@link
   *     ExtPgWebhookEventDto#getPgProviderToken()} = pgPaymentMethodId from PG provider, which is
   *     {@link PaymentMethod#getProviderToken()}.
   */
  @Override
  protected void process(ExtPgWebhookEventDto event) {
    String pgPaymentMethodId = event.getPgProviderToken();

    // Retrieve the PGAccount Information from DB using the memberId
    PgAccount pgAccount =
        pgAccountService.getPgAccountByMemberId(event.getMemberId(), event.getExtProvider());

    // Retrieve the PG PaymentMethod Information from PG provider using the pgProviderToken
    // to get the necessary details to store a relevant Model (e.g., Card)
    ExtPGPaymentMethodDto extPGPaymentMethod =
        pgServiceProvider
            .getInstance(event.getExtProvider())
            .retrievePGPaymentMethod(pgAccount, pgPaymentMethodId);

    // Store new PaymentMethod
    PaymentMethod paymentMethod =
        paymentMethodFacade.registerPaymentMethodWithDetail(extPGPaymentMethod);

    log.info("PaymentMethod successfully stored: {}", paymentMethod.getId());
  }
}
