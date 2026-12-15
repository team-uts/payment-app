package dev.teamuts.payment.domain.payment.facade.paymethod;

import dev.teamuts.payment.domain.payment.constant.PaymentMethodType;
import dev.teamuts.shared.utils.provider.Provider;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PaymentMethodDetailProcessorProvider
    extends Provider<PaymentMethodType, PaymentMethodDetailProcessor> {

  protected PaymentMethodDetailProcessorProvider(List<PaymentMethodDetailProcessor> services) {
    super(services);
  }
}
