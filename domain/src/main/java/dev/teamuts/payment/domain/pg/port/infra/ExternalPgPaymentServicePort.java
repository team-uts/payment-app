package dev.teamuts.payment.domain.pg.port.infra;

import dev.teamuts.payment.domain.payment.model.PaymentMethod;
import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import dev.teamuts.payment.domain.pg.constant.ExternalProviderType;
import dev.teamuts.payment.domain.pg.model.ExtPgPaymentTransaction;
import dev.teamuts.payment.domain.pg.model.PgAccount;
import dev.teamuts.shared.utils.provider.ProviderService;

public interface ExternalPgPaymentServicePort extends ProviderService<ExternalProviderType> {
  // Payment
  ExtPgPaymentTransaction retrievePgPaymentTransaction(PaymentTransaction transaction);

  ExtPgPaymentTransaction createPgTransaction(
      PaymentTransaction transaction, PgAccount pgAccount, PaymentMethod paymentMethod);

  ExtPgPaymentTransaction confirmPgTransaction(PaymentTransaction transaction);
}
