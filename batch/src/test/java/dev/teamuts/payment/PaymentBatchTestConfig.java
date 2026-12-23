package dev.teamuts.payment;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

@TestConfiguration(proxyBeanMethods = false)
@EnableAutoConfiguration
@ComponentScan(
    basePackages = {
      "dev.teamuts.payment.persistence",
      "dev.teamuts.payment.domain",
      "dev.teamuts.payment.infra",
      "dev.teamuts.payment.batch"
    },
    excludeFilters = {
      // exclude other job configurations for testing each job separately
      @ComponentScan.Filter(
          type = FilterType.ASPECTJ,
          pattern = {
            "dev.teamuts.payment.batch.job.**.*Config",
            "dev.teamuts.payment.batch.job.**.*Configuration",
            "dev.teamuts.payment.infra.job.**.*Job",
          })
    })
public class PaymentBatchTestConfig {}
