package dev.teamuts.payment.domain.pg.facade;

import dev.teamuts.payment.domain.payment.facade.PaymentMethodProcessor;
import dev.teamuts.payment.domain.payment.model.PaymentMethod;
import dev.teamuts.payment.domain.payment.service.PaymentMethodService;
import dev.teamuts.payment.domain.pg.constant.PgRequestType;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgPaymentMethodDto;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgWebhookEventDto;
import dev.teamuts.payment.domain.pg.model.PgAccount;
import dev.teamuts.payment.domain.pg.service.ExtPgServiceProvider;
import dev.teamuts.payment.domain.pg.service.PgAccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PaymentMethodSetupWebhookEventProcessor extends AbstractPgWebhookEventProcessor {
  private final ExtPgServiceProvider pgServiceProvider;
  private final PaymentMethodProcessor paymentMethodProcessor;
  private final PaymentMethodService paymentMethodService;
  private final PgAccountService pgAccountService;

  @Override
  public boolean supports(PgRequestType key) {
    return key == PgRequestType.PAYMENT_METHOD_SETUP;
  }

  @Override
  protected boolean checkAlreadyProcessed(ExtPgWebhookEventDto event) {
    // If the payment method is already registered, we can skip processing this event
    return paymentMethodService.isAlreadyPaymentMethodRegistered(
        event.getMemberId(), event.getAssociatedObjectId(), event.getExtPayProvider());
  }

  /**
   * Processes a payment method setup event.
   *
   * @param event Webhook Event from Payment Gateway. {@link
   *     ExtPgWebhookEventDto#getAssociatedObjectId()} = pgPaymentMethodId from PG provider, which
   *     is {@link PaymentMethod#getProviderToken()}.
   */
  @Override
  protected void process(ExtPgWebhookEventDto event) {
    String pgPaymentMethodId = event.getAssociatedObjectId();

    // Retrieve the PGAccount Information from DB using the memberId
    PgAccount pgAccount =
        pgAccountService.getPgAccountByMemberId(event.getMemberId(), event.getExtPayProvider());

    // Retrieve the PG PaymentMethod Information from PG provider using the pgProviderToken
    // to get the necessary details to store a relevant Model (e.g., Card)
    ExtPgPaymentMethodDto extPgPaymentMethod =
        pgServiceProvider
            .getInstance(event.getExtPayProvider())
            .retrievePgPaymentMethod(pgAccount, pgPaymentMethodId);

    // Store new PaymentMethod
    PaymentMethod paymentMethod =
        paymentMethodProcessor.processRegistrationWithDetail(extPgPaymentMethod);

    log.info("PaymentMethod successfully stored: {}", paymentMethod.getId());
  }
}
