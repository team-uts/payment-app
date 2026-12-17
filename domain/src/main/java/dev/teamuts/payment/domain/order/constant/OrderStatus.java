package dev.teamuts.payment.domain.order.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public enum OrderStatus {
  INIT(false, true),
  CREATED(false, true),
  PAYMENT_PENDING(false, false),
  CONFIRMED(true, false),
  CANCELED(true, false),
  FAILED(true, false);

  private final boolean isFinal;
  private final boolean updatable;

  public boolean isInit() {
    return this == OrderStatus.INIT;
  }

  public boolean isNotInit() {
    return this != OrderStatus.INIT;
  }

  public boolean isCreated() {
    return this == OrderStatus.CREATED;
  }

  public boolean isNotCreated() {
    return this != OrderStatus.CREATED;
  }

  public boolean cannotUpdateOrder() {
    return !this.isUpdatable();
  }

  public boolean isPaymentPending() {
    return this == OrderStatus.PAYMENT_PENDING;
  }
}
