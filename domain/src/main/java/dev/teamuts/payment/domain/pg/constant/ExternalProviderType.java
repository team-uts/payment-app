package dev.teamuts.payment.domain.pg.constant;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ExternalProviderType {
  NONE("none"),
  TEST("local-test"),
  STRIPE("stripe"),
  ;

  private final String pgName;

  private static final Map<String, ExternalProviderType> PG_NAME_MAP =
      Arrays.stream(ExternalProviderType.values())
          .collect(Collectors.toUnmodifiableMap(ExternalProviderType::getPgName, e -> e));

  public static ExternalProviderType fromPGName(String pgName) {
    return PG_NAME_MAP.getOrDefault(pgName, NONE);
  }
}
