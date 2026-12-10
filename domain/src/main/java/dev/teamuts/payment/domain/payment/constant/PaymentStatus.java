package dev.teamuts.payment.domain.payment.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public enum PaymentStatus {
  INIT(Integer.MAX_VALUE, false),
  PROCESSING(2, false),
  PENDING(3, false),
  COMPLETED(1, true),
  FAILED(4, true),
  CANCELED(5, true);

  private final int decideOrder;
  private final boolean isFinal;

  public boolean isInit() {
    return this == PaymentStatus.INIT;
  }

  public boolean isNotInit() {
    return this != PaymentStatus.INIT;
  }

  public boolean isProcessing() {
    return this == PaymentStatus.PROCESSING;
  }

  public boolean isNotCompleted() {
    return this != PaymentStatus.COMPLETED;
  }

  public boolean isFinalized() {
    return this.isFinal();
  }
}
