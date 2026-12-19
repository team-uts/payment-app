package dev.teamuts.payment.infra.common.config;

import dev.teamuts.payment.infra.point.client.PointBalanceHttpClient;
import dev.teamuts.payment.infra.point.client.PointHttpClient;
import lombok.RequiredArgsConstructor;
import org.apache.hc.core5.util.Timeout;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.http.client.ClientHttpRequestFactoryBuilder;
import org.springframework.boot.http.client.HttpClientSettings;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(ServiceClientProperties.class)
@RequiredArgsConstructor
public class RestClientConfig {
  private final ServiceClientProperties serviceClientProps;
  private final HttpClientSettings httpClientSettings;
  private final ClientHttpRequestFactoryBuilder<?> requestFactoryBuilder;
  private final RestClient.Builder builder;

  @Bean
  public PointHttpClient pointHttpClient(@Qualifier("pointRestClient") RestClient pointRestClient) {
    return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(pointRestClient))
        .build()
        .createClient(PointHttpClient.class);
  }

  @Bean
  public PointBalanceHttpClient pointBalanceHttpClient(
      @Qualifier("pointRestClient") RestClient pointRestClient) {
    return HttpServiceProxyFactory.builderFor(RestClientAdapter.create(pointRestClient))
        .build()
        .createClient(PointBalanceHttpClient.class);
  }

  @Bean("pointRestClient")
  public RestClient pointRestClient() {
    return createRestClient(serviceClientProps.point());
  }

  private RestClient createRestClient(ServiceClientProperties.ClientProperties clientProps) {
    var requestFactory =
        ClientHttpRequestFactoryBuilder.httpComponents()
            .withSocketConfigCustomizer(socketConfigCustomizer ->
                socketConfigCustomizer.setSoTimeout(Timeout.of(clientProps.socketTimeout())))
            .build(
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
