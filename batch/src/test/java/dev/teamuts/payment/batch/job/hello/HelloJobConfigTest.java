package dev.teamuts.payment.batch.job.hello;

import static org.assertj.core.api.Assertions.assertThat;

import dev.teamuts.payment.batch.job.AbstractBatchJobTest;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(HelloJobConfig.class)
public class HelloJobConfigTest extends AbstractBatchJobTest {
  @Test
  @Override
  protected void execute() throws Exception {
    // given
    var params = Map.of("targetDate", LocalDate.of(2026, 1, 1), "stringParam", "hello");

    // when
    JobExecution jobExecution = launchJob(params);

    // then
    assertThat(jobExecution.getStatus()).isEqualTo(BatchStatus.COMPLETED);
    assertThat(jobExecution.getAllFailureExceptions()).isEmpty();
    assertThat(jobExecution.getStepExecutions()).hasSize(2);
  }
}
