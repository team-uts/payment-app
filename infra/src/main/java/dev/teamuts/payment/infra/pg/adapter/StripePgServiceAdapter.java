package dev.teamuts.payment.infra.pg.adapter;

import com.stripe.StripeClient;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Customer;
import com.stripe.model.Event;
import com.stripe.model.PaymentMethod;
import com.stripe.model.SetupIntent;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.SetupIntentCreateParams;
import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.constant.PgRequestType;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgAccountDto;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgPaymentMethodDto;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgPaymentMethodOperationDto;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgWebhookEventDto;
import dev.teamuts.payment.domain.pg.error.PgProviderErrorCode;
import dev.teamuts.payment.domain.pg.model.PgAccount;
import dev.teamuts.payment.domain.pg.port.infra.ExternalPgServicePort;
import dev.teamuts.payment.infra.pg.constant.StripeOperationType;
import dev.teamuts.payment.infra.pg.constant.StripePaymentMethodType;
import dev.teamuts.payment.infra.pg.constant.StripeWebhookEventType;
import dev.teamuts.payment.infra.pg.dto.StripeWebhookPayload;
import dev.teamuts.payment.infra.pg.utils.StripeOperationExecutor;
import dev.teamuts.payment.infra.pg.utils.StripeWebhookSecretManager;
import dev.teamuts.payment.infra.pg.webhook.stripe.StripeWebhookEventMapperProvider;
import dev.teamuts.shared.domain.annotation.InfraAdapter;
import dev.teamuts.shared.error.exception.SystemException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@InfraAdapter
@RequiredArgsConstructor
public class StripePgServiceAdapter implements ExternalPgServicePort {
  private static final ExternalPayProviderType PG_PROVIDER = ExternalPayProviderType.STRIPE;
  private static final String WEBHOOK_HEADER_NAME = "Stripe-Signature";

  private final StripeClient stripeClient;
  private final StripeWebhookSecretManager webhookSecretManager;
  private final StripeWebhookEventMapperProvider webhookEventMapperProvider;
  private final StripeOperationExecutor stripeExecutor;

  @Override
  public boolean supports(ExternalPayProviderType key) {
    return key == PG_PROVIDER;
  }

  /**
   * Creates a new Customer object in Stripe. (AccountV2 is not supported by Stripe for sandbox.)
   *
   * @param memberId Member ID in the database
   * @param email Email address of the member
   * @return Account DTO from PG containing the created Stripe "Customer ID"
   */
  @Override
  public ExtPgAccountDto createNewAccount(Long memberId, String email) {
    return stripeExecutor.execute(
        StripeOperationType.CREATE_CUSTOMER,
        operationType -> {
          CustomerCreateParams params =
              CustomerCreateParams.builder()
                  .setEmail(email)
                  .setName(memberId.toString())
                  .putMetadata(operationType.getMetadataKey(), memberId.toString())
                  .build();

          Customer customer = stripeClient.v1().customers().create(params);
          String userId = customer.getName();

          return ExtPgAccountDto.builder()
              .memberId(Long.parseLong(userId))
              .pgAccountId(customer.getId())
              .pgProvider(PG_PROVIDER)
              .build();
        });
  }

  /**
   * Sets up a payment method request for the given PG account.
   *
   * @param pgAccount The PG account for which to set up the payment method. It is managed in the
   *     database and contains the "Stripe Customer ID" (not using AccountV2).
   * @return The result of the payment method setup.
   */
  @Override
  public ExtPgPaymentMethodOperationDto setupPaymentMethodRequest(PgAccount pgAccount) {
    return stripeExecutor.execute(
        StripeOperationType.CREATE_SETUP_INTENT,
        operationType -> {
          // Parms: **Stripe Customer ID** (not AccountV2 ID)
          // Parms: Member ID (for metadata)
          SetupIntentCreateParams params =
              SetupIntentCreateParams.builder()
                  .setCustomer(pgAccount.getPgAccountId())
                  .setAutomaticPaymentMethods(
                      SetupIntentCreateParams.AutomaticPaymentMethods.builder()
                          .setEnabled(true)
                          .build())
                  .putMetadata(operationType.getMetadataKey(), pgAccount.getMemberId().toString())
                  .build();

          SetupIntent setupIntent = stripeClient.v1().setupIntents().create(params);
          String userId = setupIntent.getMetadata().get(operationType.getMetadataKey());

          return ExtPgPaymentMethodOperationDto.builder()
              .memberId(Long.parseLong(userId))
              .pgOperationId(setupIntent.getId())
              .pgOperationName(operationType.name())
              .pgAccountId(setupIntent.getCustomer())
              .pgProvider(PG_PROVIDER)
              .pgProviderSecret(setupIntent.getClientSecret())
              .build();
        });
  }

  /**
   * Retrieves a payment method from Stripe using the given PG account and payment method ID.
   *
   * <p>Here, we can check the payment method type (e.g., card, bank account).
   *
   * @param pgAccount The PG account containing the Stripe Customer ID.
   * @param pgPaymentMethodId The ID of the payment method to retrieve.
   * @return The retrieved payment method DTO.
   */
  @Override
  public ExtPgPaymentMethodDto retrievePgPaymentMethod(
      PgAccount pgAccount, String pgPaymentMethodId) {
    return stripeExecutor.execute(
        StripeOperationType.RETRIEVE_PAYMENT_METHOD,
        operationType -> {
          PaymentMethod stripePaymentMethod =
              stripeClient
                  .v1()
                  .customers()
                  .paymentMethods()
                  .retrieve(pgAccount.getPgAccountId(), pgPaymentMethodId);

          StripePaymentMethodType stripePaymentMethodType =
              StripePaymentMethodType.fromTypeName(stripePaymentMethod.getType());

          return ExtPgPaymentMethodDto.builder()
              .memberId(pgAccount.getMemberId())
              .pgPaymentMethodId(stripePaymentMethod.getId())
              .pgProvider(PG_PROVIDER)
              .detail(stripePaymentMethodType.getConverter().apply(stripePaymentMethod))
              .build();
        });
  }

  @Override
  public String getWebhookHeaderName() {
    return WEBHOOK_HEADER_NAME;
  }

  /**
   * Parses a webhook event from the Stripe API based on the {@link StripeWebhookEventType}.
   *
   * @param requestType The type of request that the webhook event corresponds to.
   * @param payload The raw payload from the webhook.
   * @param secret The signature from the webhook header.
   */
  @Override
  public ExtPgWebhookEventDto parseWebhookEvent(
      PgRequestType requestType, String payload, String secret) {
    String endpointSecret = webhookSecretManager.getEndpointSecret(requestType);

    try {
      Event event = stripeClient.constructEvent(payload, secret, endpointSecret);
      StripeWebhookEventType eventType = StripeWebhookEventType.fromEventTypeName(event.getType());

      // convert to StripeWebhookPayload based on the StripeWebhookEventType
      StripeWebhookPayload stripePayload =
          webhookEventMapperProvider.getInstance(eventType).convert(event);

      return ExtPgWebhookEventDto.of(PG_PROVIDER, requestType, stripePayload);
    } catch (SignatureVerificationException e) {
      log.error(e.getMessage());

      throw SystemException.of(PgProviderErrorCode.WEBHOOK_VERIFICATION_FAILED);
    } catch (Exception e) {
      log.error(e.getMessage());

      throw SystemException.of(PgProviderErrorCode.WEBHOOK_PAYLOAD_PARSING_FAILED);
    }
  }
}
