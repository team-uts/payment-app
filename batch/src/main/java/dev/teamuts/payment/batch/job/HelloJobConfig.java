package dev.teamuts.payment.batch.job;

import dev.teamuts.shared.batch.BatchJobFactory;
import dev.teamuts.shared.batch.UniqueRunIdIncrementer;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.configuration.annotation.JobScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.infrastructure.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration(proxyBeanMethods = false)
@RequiredArgsConstructor
public class HelloJobConfig {
  private final BatchJobFactory batchJobFactory;
  private final UniqueRunIdIncrementer uniqueRunIdIncrementer;

  @Bean
  Job helloJob(Step helloStep1, Step helloStep2) {
    return batchJobFactory
        .job("helloJob")
        .incrementer(uniqueRunIdIncrementer)
        .start(helloStep1)
        .next(helloStep2)
        .build();
  }

  @Bean
  @JobScope
  Step helloStep1(
      @Value("#{jobParameters['targetDate']}") LocalDate targetDate,
      @Value("#{jobParameters['stringParam']}") String stringParam) {
    return batchJobFactory
        .tasklet(
            "helloStep1",
            (contribution, chunkContext) -> {
              log.info("task 1 >> LocalDate: {}", targetDate);
              log.info("task 1 >> String: {}", stringParam);

              return RepeatStatus.FINISHED;
            })
        .build();
  }

  @Bean
  @JobScope
  Step helloStep2(
      @Value("#{jobParameters['targetDate']}") LocalDate targetDate,
      @Value("#{jobParameters['stringParam']}") String stringParam) {
    return batchJobFactory
        .tasklet(
            "helloStep2",
            (contribution, chunkContext) -> {
              log.info("task 2 >> LocalDate: {}", targetDate);
              log.info("task 2 >> String: {}", stringParam);

              return RepeatStatus.FINISHED;
            })
        .build();
  }
}
