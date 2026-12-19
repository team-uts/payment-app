package dev.teamuts.payment.domain.payment.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * {@link READY}: corresponding transactions was created but not yet processed by external systems (e.g., PG or Point system)
 * {@link PENDING}: corresponding transactions was processed by external systems, but it should be reprocessed by batch job later.
 * </pre>
 */
@Getter
@AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public enum PaymentStatus {
  INIT(Integer.MAX_VALUE, false, true),
  READY(2, false, true),
  PENDING(3, false, false),
  COMPLETED(1, true, false),
  FAILED(4, true, false),
  CANCELED(5, true, false);

  private final int decideOrder;
  private final boolean isFinal;
  private final boolean updatable;

  public boolean isInit() {
    return this == PaymentStatus.INIT;
  }

  public boolean isNotInit() {
    return this != PaymentStatus.INIT;
  }

  public boolean isReady() {
    return this == PaymentStatus.READY;
  }

  public boolean isNotCompleted() {
    return this != PaymentStatus.COMPLETED;
  }

  public boolean isFinalized() {
    return this.isFinal();
  }

  public boolean isNotUpdatable() {
    return !this.updatable;
  }
}
