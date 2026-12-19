package dev.teamuts.payment.domain.pg.constant;

import lombok.AllArgsConstructor;

@AllArgsConstructor
public enum PgWebhookEventProcessResultType {
  SUCCESS(PgRequestStatus.COMPLETED),
  FAILURE(PgRequestStatus.FAILED),
  PENDING(null);

  private final PgRequestStatus requestStatus;

  public PgRequestStatus getPgRequestStatus() {
    if (requestStatus == null) {
      throw new UnsupportedOperationException("no PgRequestStatus mapping for " + name());
    }
    return requestStatus;
  }
}
