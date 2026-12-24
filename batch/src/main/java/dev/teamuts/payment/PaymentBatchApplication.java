package dev.teamuts.payment;

import dev.teamuts.shared.config.AppModule;
import dev.teamuts.shared.utils.AppTimeUtils;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class PaymentBatchApplication {

  public static void main(String[] args) {
    AppTimeUtils.setDefaultTimezone();

    ConfigurableApplicationContext context =
        new SpringApplicationBuilder(PaymentBatchApplication.class)
            .web(WebApplicationType.NONE)
            .properties("spring.config.name=%s".formatted(AppModule.getApplicationModuleNames()))
            .run(args);

    // https://spring.io/guides/gs/batch-processing
    System.exit(SpringApplication.exit(context));
  }
}
