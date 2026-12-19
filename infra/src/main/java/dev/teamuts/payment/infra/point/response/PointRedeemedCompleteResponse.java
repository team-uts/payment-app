package dev.teamuts.payment.infra.point.response;

import dev.teamuts.payment.domain.point.constant.OwnerType;

public record PointRedeemedCompleteResponse(
    Long memberId, OwnerType ownerType, PointTransactionResponse pointTransaction) {}
