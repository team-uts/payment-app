package dev.teamuts.payment.infra.pg.constant;

import dev.teamuts.payment.domain.payment.constant.ExtOperationType;

public enum TestPgOperationType implements ExtOperationType {
  RETRIEVE_PAYMENT_TRANSACTION,
  CREATE_PAYMENT_TRANSACTION,
  CONFIRM_PAYMENT_TRANSACTION,
}
