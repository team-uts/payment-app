package dev.teamuts.payment.domain.payment.model.sub;

import dev.teamuts.shared.domain.constant.Currency;
import dev.teamuts.shared.domain.model.Money;
import dev.teamuts.shared.domain.model.Point;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder(access = lombok.AccessLevel.PRIVATE)
@AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class PaymentAmounts {
  private final Money payAmount;
  private final Point pointAmount;

  public static PaymentAmounts of(Money payAmount, Point pointAmount) {
    return new PaymentAmounts(payAmount, pointAmount);
  }

  public static PaymentAmounts of(BigDecimal payAmount, BigDecimal pointAmount, Currency currency) {
    return new PaymentAmounts(Money.of(payAmount, currency), Point.of(pointAmount, currency));
  }

  public Currency getCurrency() {
    return payAmount.getCurrency();
  }

  public boolean hasPayAmount() {
    return payAmount.isGreaterThanZero();
  }

  public boolean hasPointAmount() {
    return pointAmount.isGreaterThanZero();
  }

  public boolean hasNoPayAmount() {
    return !hasPayAmount();
  }

  public boolean hasNoPointAmount() {
    return !hasPointAmount();
  }

  public boolean isEqual(PaymentAmounts other) {
    return this.payAmount.isEqual(other.getPayAmount())
        && this.pointAmount.isEqual(other.getPointAmount());
  }

  public boolean isNotEqual(PaymentAmounts other) {
    return !isEqual(other);
  }

  public Money getTotalAmount() {
    return payAmount.plus(Money.fromPoint(pointAmount));
  }

  public interface AmountComparable {
    boolean isEqual(PaymentAmounts other);

    boolean isNotEqual(PaymentAmounts other);
  }
}
