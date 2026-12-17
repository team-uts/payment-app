package dev.teamuts.payment.domain.order.model;

import dev.teamuts.payment.domain.order.dto.PayOrderCommand;
import dev.teamuts.shared.domain.model.Money;
import dev.teamuts.shared.domain.model.Point;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = lombok.AccessLevel.PRIVATE)
@Builder(access = lombok.AccessLevel.PRIVATE, toBuilder = true)
public class OrderRequest {
  private final ExternalOrderKey externalOrderKey;
  private final Long payMethodId;
  private final Money totalAmount;
  private final Point pointAmount;

  public static OrderRequest of(PayOrderCommand command) {
    if (command.totalAmount().isLessThan(Money.fromPoint(command.pointAmount()))) {
      throw new IllegalArgumentException(
          "Total amount must be greater than or equal to point amount");
    }

    return OrderRequest.builder()
        .externalOrderKey(ExternalOrderKey.of(command.extOrderNum(), command.serviceType()))
        .payMethodId(command.payMethodId())
        .totalAmount(command.totalAmount())
        .pointAmount(command.pointAmount())
        .build();
  }
}
