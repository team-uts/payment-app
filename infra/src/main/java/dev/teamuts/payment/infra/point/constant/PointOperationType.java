package dev.teamuts.payment.infra.point.constant;

import dev.teamuts.payment.domain.payment.constant.ExtOperationType;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public enum PointOperationType implements ExtOperationType {
  VALIDATE_POINT_USAGE("Validate point usage for payment"),
  REDEEM_USER_POINTS("Redeem user points for payment"),
  RETRIEVE_POINT_TRANSACTION("Retrieve point transaction information");

  private final String description;
}
