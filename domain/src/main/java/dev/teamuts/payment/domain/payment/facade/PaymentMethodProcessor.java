package dev.teamuts.payment.domain.payment.facade;

import dev.teamuts.payment.domain.payment.constant.PaymentMethodType;
import dev.teamuts.payment.domain.payment.facade.paymethod.PaymentMethodDetailProcessorProvider;
import dev.teamuts.payment.domain.payment.model.BankAccount;
import dev.teamuts.payment.domain.payment.model.Card;
import dev.teamuts.payment.domain.payment.model.PaymentMethod;
import dev.teamuts.payment.domain.payment.model.PaymentMethodDetail;
import dev.teamuts.payment.domain.payment.service.PaymentMethodService;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgPaymentMethodDto;
import dev.teamuts.shared.data.annotation.AppTransactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentMethodProcessor {
  private final PaymentMethodService paymentMethodService;
  private final PaymentMethodDetailProcessorProvider pmDetailProcessorProvider;

  /**
   * Processes the registration of a new PaymentMethod and new PaymentMethodDetail <br>
   * ({@link Card}, {@link BankAccount} ...) in the database based on {@link PaymentMethodType}.
   *
   * @param extPgPaymentMethod PaymentMethod from PG with its detail information
   * @return PaymentMethod registered in the database with its corresponding Card or BankAccount...
   */
  @AppTransactional
  public PaymentMethod processRegistrationWithDetail(ExtPgPaymentMethodDto extPgPaymentMethod) {

    PaymentMethod storedPaymentMethod =
        paymentMethodService.registerNewPaymentMethod(extPgPaymentMethod);

    // Register the PaymentMethod Detail based on the method type (e.g., CARD, BANK_ACCOUNT, etc.)
    PaymentMethodDetail paymentMethodDetail =
        pmDetailProcessorProvider
            .getInstance(extPgPaymentMethod.getDetail().methodType())
            .registerPaymentMethodDetail(storedPaymentMethod, extPgPaymentMethod.getDetail());

    storedPaymentMethod.updateDetail(paymentMethodDetail);

    return storedPaymentMethod;
  }
}
