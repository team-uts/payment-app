package dev.teamuts.payment.domain.pg.port.infra.spec;

import dev.teamuts.payment.domain.pg.constant.PgWebhookEventStatus;

public interface PgWebhookPayloadParsable {
  Long getMemberId();

  String getPgRequestId();

  String getPgProviderToken();

  String getPgOperationName();

  String getPgBaseOperationName();

  String getPgDetailedMessage();

  PgWebhookEventStatus getWebhookEventStatus();
}
