package dev.teamuts.payment.infra.point.request;

import dev.teamuts.payment.domain.payment.constant.PaymentType;
import dev.teamuts.payment.domain.payment.model.PaymentTransaction;
import dev.teamuts.payment.domain.point.constant.OwnerType;
import dev.teamuts.shared.domain.constant.Currency;
import java.math.BigDecimal;
import java.time.ZonedDateTime;

public record PointRedeemRequest(
    Long memberId,
    OwnerType ownerType,
    Long paymentId,
    PaymentType paymentType,
    BigDecimal payAmount,
    BigDecimal pointAmount,
    Currency currency,
    ZonedDateTime pgTransactedAt) {
  public static PointRedeemRequest userBalance(
      PaymentTransaction transaction, ZonedDateTime pgTransactedAt) {
    return new PointRedeemRequest(
        transaction.getMemberId(),
        OwnerType.USER,
        transaction.getPaymentId(),
        transaction.getPaymentType(),
        BigDecimal.ZERO,
        transaction.getAmount().getValue(),
        transaction.getAmount().getCurrency(),
        pgTransactedAt);
  }
}
