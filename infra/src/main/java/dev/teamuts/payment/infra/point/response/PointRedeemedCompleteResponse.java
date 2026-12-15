package dev.teamuts.payment.infra.point.response;

import dev.teamuts.shared.domain.constant.Currency;
import java.math.BigDecimal;

public record PointRedeemedCompleteResponse(
    Long memberId,
    String ownerType,
    Long pointTransactionId,
    BigDecimal pointAmount,
    Currency currency) {}
