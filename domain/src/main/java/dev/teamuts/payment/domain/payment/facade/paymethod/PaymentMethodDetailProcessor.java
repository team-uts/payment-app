package dev.teamuts.payment.domain.payment.facade.paymethod;

import dev.teamuts.payment.domain.payment.constant.PaymentMethodType;
import dev.teamuts.payment.domain.payment.model.PaymentMethod;
import dev.teamuts.payment.domain.payment.model.PaymentMethodDetail;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPGPaymentMethodDto.ExtPGPaymentMethodDetail;
import dev.teamuts.shared.utils.provider.ProviderService;

public interface PaymentMethodDetailProcessor extends ProviderService<PaymentMethodType> {
  PaymentMethodDetail registerPaymentMethodDetail(
      PaymentMethod paymentMethod, ExtPGPaymentMethodDetail detail);
}
