package dev.teamuts.payment.domain.payment.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public enum PaymentMethodType {
  TEST(true),
  CARD(true),
  BANK_ACCOUNT(true),
  POINT(false),
  ;

  private final boolean requirePg;
}
