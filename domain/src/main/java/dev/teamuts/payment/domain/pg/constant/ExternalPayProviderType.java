package dev.teamuts.payment.domain.pg.constant;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ExternalPayProviderType {
  NONE("none"),
  TEST("local-test"),
  STRIPE("stripe"),
  ;

  private final String pgName;

  private static final Map<String, ExternalPayProviderType> PG_NAME_MAP =
      Arrays.stream(ExternalPayProviderType.values())
          .collect(Collectors.toUnmodifiableMap(ExternalPayProviderType::getPgName, e -> e));

  public static ExternalPayProviderType fromPGName(String pgName) {
    return PG_NAME_MAP.getOrDefault(pgName, NONE);
  }
}
