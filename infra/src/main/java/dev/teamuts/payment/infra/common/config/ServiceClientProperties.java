package dev.teamuts.payment.infra.common.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "services")
public record ServiceClientProperties(ClientProperties point) {

  public record ClientProperties(
      String baseUrl, Duration connectTimeout, Duration readTimeout, Duration socketTimeout) {}
}
