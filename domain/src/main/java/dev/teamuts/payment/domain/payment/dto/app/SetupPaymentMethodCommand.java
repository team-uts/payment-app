package dev.teamuts.payment.domain.payment.dto.app;

import dev.teamuts.payment.domain.pg.constant.ExternalProviderType;

public record SetupPaymentMethodCommand(
    Long memberId, String email, ExternalProviderType extProvider) {}
