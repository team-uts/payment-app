package dev.teamuts.payment.infra.pg.constant;

import static dev.teamuts.payment.domain.pg.constant.PgRequestType.*;

import dev.teamuts.payment.domain.payment.constant.ExtOperationType;
import dev.teamuts.payment.domain.pg.constant.PgRequestType;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum StripeOperationType implements ExtOperationType {
  CREATE_CUSTOMER(ACCOUNT, List.of("user_id"), false),
  CREATE_SETUP_INTENT(PAYMENT_METHOD_SETUP, List.of("user_id"), false),
  RETRIEVE_PAYMENT_METHOD(PAYMENT_METHOD, null, false),
  CREATE_PAYMENT_INTENT(PAYMENT, List.of("user_id", "payment_id", "ext_order_no"), false),
  CONFIRM_PAYMENT_INTENT(PAYMENT, null, false),
  RETRIEVE_PAYMENT_INTENT(PAYMENT, null, false),
  WEBHOOK_SETUP_INTENT(PAYMENT_METHOD_SETUP, List.of("user_id"), true),
  WEBHOOK_PAYMENT_INTENT(PAYMENT, CREATE_PAYMENT_INTENT.getMetadataKeys(), true),
  ;

  private final PgRequestType requestType;
  private final List<String> metadataKeys;
  private final Boolean webhookOperation;

  public Map<String, String> generateMetadataMap(Object... values) {
    if (metadataKeys == null || metadataKeys.isEmpty()) {
      throw new IllegalStateException(
          "This operation type does not have any metadata keys defined.");
    }

    if (values.length != metadataKeys.size()) {
      throw new IllegalArgumentException(
          "The number of values must match the number of metadata keys.");
    }

    return IntStream.range(0, metadataKeys.size())
        .boxed()
        .collect(Collectors.toMap(metadataKeys::get, i -> values[i].toString()));
  }
}
