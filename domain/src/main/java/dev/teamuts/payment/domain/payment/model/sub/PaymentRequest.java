package dev.teamuts.payment.domain.payment.model.sub;

import dev.teamuts.payment.domain.order.dto.PayOrderCommand;
import dev.teamuts.payment.domain.payment.constant.PaymentType;
import dev.teamuts.payment.domain.payment.model.Payment;
import dev.teamuts.shared.domain.model.Money;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Delegate;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class PaymentRequest {
  private Long payMethodId;

  @Delegate(excludes = PaymentAmounts.AmountComparable.class)
  private PaymentAmounts amounts;

  private PaymentType paymentType;

  public static PaymentRequest customerRequest(PayOrderCommand command) {
    return new PaymentRequest(
        command.payMethodId(),
        PaymentAmounts.of(
            command.totalAmount().minus(Money.fromPoint(command.pointAmount())),
            command.pointAmount()),
        PaymentType.fromCustomerServiceType(command.serviceType()));
  }

  public boolean isSameWith(Payment payment) {
    return this.amounts.isEqual(payment.getAmounts())
        && Objects.equals(payment.getPayMethodId(), this.payMethodId);
  }

  public boolean hasOnlyPointUsage() {
    return hasNoPayAmount() && hasPointAmount();
  }

  public boolean hasNotOnlyPointUsage() {
    return !hasOnlyPointUsage();
  }
}
