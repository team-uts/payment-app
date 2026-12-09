package dev.teamuts.payment.infra.common.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(ServiceClientProperties.class)
@RequiredArgsConstructor
public class RestClientConfig {
  private final ServiceClientProperties serviceClientProps;
  private final HttpClientSettings httpClientSettings;
  private final ClientHttpRequestFactoryBuilder<?> requestFactoryBuilder;
  private final RestClient.Builder builder;

  @Bean("pointRestClient")
  public RestClient pointRestClient() {
    return createRestClient(serviceClientProps.point());
  }

  private RestClient createRestClient(ServiceClientProperties.ClientProperties clientProps) {
    var requestFactory =
        requestFactoryBuilder.build(
            HttpClientSettings.defaults()
                .withConnectTimeout(clientProps.connectTimeout())
                .withReadTimeout(clientProps.readTimeout())
                .orElse(httpClientSettings));

    return builder
        .baseUrl(clientProps.baseUrl()) // base URL for the service
        .requestFactory(requestFactory) // timeout
        .build();
  }
}
