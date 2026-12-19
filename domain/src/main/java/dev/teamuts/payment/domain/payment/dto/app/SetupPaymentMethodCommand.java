package dev.teamuts.payment.domain.payment.dto.app;

import dev.teamuts.payment.domain.pg.constant.ExternalPayProviderType;

public record SetupPaymentMethodCommand(
    Long memberId, String email, ExternalPayProviderType extPayProvider) {}
