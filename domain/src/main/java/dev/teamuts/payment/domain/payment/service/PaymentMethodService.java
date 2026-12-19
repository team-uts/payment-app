package dev.teamuts.payment.domain.payment.service;

import dev.teamuts.payment.domain.payment.model.PaymentMethod;
import dev.teamuts.payment.domain.payment.port.persistence.PaymentMethodReaderPort;
import dev.teamuts.payment.domain.payment.port.persistence.PaymentMethodStorePort;
import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;
import dev.teamuts.payment.domain.pg.dto.infra.ExtPgPaymentMethodDto;
import dev.teamuts.shared.data.annotation.AppTransactional;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentMethodService {
  private final PaymentMethodReaderPort paymentMethodReaderPort;
  private final PaymentMethodStorePort paymentMethodStorePort;

  public List<PaymentMethod> getPaymentMethodList(Long memberId) {
    return paymentMethodReaderPort.retrievePaymentMethodsByMemberId(memberId);
  }

  public PaymentMethod getActivePaymentMethodById(Long paymentMethodId) {
    PaymentMethod paymentMethod =
        paymentMethodReaderPort.retrievePaymentMethodById(paymentMethodId);

    paymentMethod.checkIfActive();

    return paymentMethod;
  }

  @AppTransactional
  public PaymentMethod registerNewPaymentMethod(ExtPgPaymentMethodDto extPgPaymentMethod) {
    PaymentMethod paymentMethod = PaymentMethod.newActivePgMethod(extPgPaymentMethod);

    return paymentMethodStorePort.store(paymentMethod);
  }

  public boolean isAlreadyPaymentMethodRegistered(
      Long memberId, String providerToken, ExternalPayProviderType extPayProvider) {
    return paymentMethodReaderPort.existsByParameters(memberId, providerToken, extPayProvider);
  }
}
