package dev.teamuts.payment.infra.point.response;

import dev.teamuts.payment.domain.point.constant.OwnerType;
import dev.teamuts.shared.domain.constant.Currency;
import java.math.BigDecimal;

public record PointTransactionResponse(
    Long transactionId,
    OwnerType ownerType,
    String transactionType,
    String operationType,
    BigDecimal cashAmount,
    BigDecimal expAmount,
    BigDecimal adjustAmount,
    BigDecimal afterBalanceAmount,
    Currency currency) {}
