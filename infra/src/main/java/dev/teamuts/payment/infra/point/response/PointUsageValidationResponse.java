package dev.teamuts.payment.infra.point.response;

import java.math.BigDecimal;
import java.util.Currency;

public record PointUsageValidationResponse(
    Long memberId,
    String ownerType,
    BigDecimal amount,
    BigDecimal balanceAmount,
    Currency currency,
    String status,
    Boolean canUse) {}
