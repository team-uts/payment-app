package dev.teamuts.payment.domain.payment.constant;

import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** PENDING: specially, handling PG Timeout issue */
@Getter
@AllArgsConstructor
public enum PaymentTransactionStatus {
  INIT(false),
  READY(false),
  PENDING(false), // should check first the PG transaction status from PG provider.
  ACTION_REQUIRED(false), // e.g., 3D authentication required (on banking app)
  COMPLETED(true),
  CANCELED(true),
  FAILED(false);

  private final boolean isFinal;

  public static final Set<PaymentTransactionStatus> PG_PAY_PROCESSABLE_STATUSES =
      Set.of(INIT, READY);

  public static final Set<PaymentTransactionStatus> POINT_PAY_PROCESSABLE_STATUSES =
      Set.of(INIT, READY);

  public boolean isInit() {
    return this == PaymentTransactionStatus.INIT;
  }

  public boolean isNotInit() {
    return !isInit();
  }

  public boolean isReady() {
    return this == PaymentTransactionStatus.READY;
  }

  public boolean isPending() {
    return this == PaymentTransactionStatus.PENDING;
  }

  public boolean isFailed() {
    return this == PaymentTransactionStatus.FAILED;
  }

  public boolean isCompleted() {
    return this == PaymentTransactionStatus.COMPLETED;
  }

  public boolean isNotCompleted() {
    return !isCompleted();
  }

  public boolean isFinalized() {
    return this.isFinal();
  }

  public boolean isNotFinalized() {
    return !isFinalized();
  }
}
