package dev.teamuts.payment.domain.order.model;

import dev.teamuts.payment.domain.order.constant.AppServiceType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class ExternalOrderKey {
  private final String extOrderNum;
  private final AppServiceType serviceType;

  public static ExternalOrderKey of(String extOrderNum, AppServiceType serviceType) {
    return new ExternalOrderKey(extOrderNum, serviceType);
  }
}
