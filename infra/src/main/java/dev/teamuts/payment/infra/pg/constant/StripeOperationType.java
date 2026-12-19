package dev.teamuts.payment.infra.pg.constant;

import static dev.teamuts.payment.domain.pg.constant.PgRequestType.*;

import dev.teamuts.payment.domain.payment.constant.ExtOperationType;
import dev.teamuts.payment.domain.pg.constant.PgRequestType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum StripeOperationType implements ExtOperationType {
  CREATE_CUSTOMER(ACCOUNT, "user_id", false),
  CREATE_SETUP_INTENT(PAYMENT_METHOD_SETUP, "user_id", false),
  RETRIEVE_PAYMENT_METHOD(PAYMENT_METHOD, null, false),
  CREATE_PAYMENT_INTENT(PAYMENT, null, false),
  CONFIRM_PAYMENT_INTENT(PAYMENT, null, false),
  RETRIEVE_PAYMENT_INTENT(PAYMENT, null, false),
  WEBHOOK_SETUP_INTENT(PAYMENT_METHOD_SETUP, "user_id", true),
  WEBHOOK_PAYMENT_INTENT(PAYMENT, null, true),
  ;

  private final PgRequestType requestType;
  private final String metadataKey;
  private final Boolean webhookOperation;
}
