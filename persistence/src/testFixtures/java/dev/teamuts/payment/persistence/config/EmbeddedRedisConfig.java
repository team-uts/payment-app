package dev.teamuts.payment.persistence.config;

import java.io.IOException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.DynamicPropertyRegistrar;
import redis.embedded.RedisServer;

@TestConfiguration(proxyBeanMethods = false)
public class EmbeddedRedisConfig {
  @Bean(initMethod = "start", destroyMethod = "stop")
  RedisServer embeddedRedisServer(
      @Value("${spring.data.redis.host}") String host, @Value("${spring.data.redis.port}") int port)
      throws IOException {
    return RedisServer.newRedisServer()
        .bind(host)
        .port(port)
        .setting("maxmemory 128mb")
        .setting("save \"\"")
        .setting("appendonly no")
        .build();
  }

  @Bean
  DynamicPropertyRegistrar embeddedRedisProperties(RedisServer redisServer) {
    return registry -> registry.add("spring.data.redis.port", () -> redisServer.ports().getFirst());
  }
}
