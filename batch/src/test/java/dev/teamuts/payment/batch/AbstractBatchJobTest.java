package dev.teamuts.payment.batch;

import dev.teamuts.payment.PaymentBatchTestConfig;
import dev.teamuts.payment.persistence.config.EmbeddedRedisConfig;
import dev.teamuts.shared.batch.BatchUniqueParamsBuilder;
import dev.teamuts.shared.utils.AppTimeUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.batch.test.JobRepositoryTestUtils;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBatchTest
@ActiveProfiles({"test", "batch"})
@SpringBootTest(
    classes = {PaymentBatchTestConfig.class, EmbeddedRedisConfig.class},
    webEnvironment = SpringBootTest.WebEnvironment.NONE,
    properties = {
      "spring.config.name=application,application-domain,application-infra,application-persistence"
    })
public abstract class AbstractBatchJobTest {
  private static final String TEST_KEY_PREFIX = "test-payment";

  @Autowired private JobRepositoryTestUtils jobRepositoryTestUtils;
  @Autowired protected JobOperatorTestUtils jobOperatorTestUtils;

  private final List<JobExecution> jobExecutions = new ArrayList<>();

  @BeforeAll
  static void setUp() {
    AppTimeUtils.setDefaultTimezone();
  }

  @AfterEach
  void tearDown() {
    jobRepositoryTestUtils.removeJobExecutions(jobExecutions);
    jobExecutions.clear();
  }

  protected JobExecution launchJob() throws Exception {
    return launchJob(Map.of());
  }

  protected JobExecution launchJob(Map<String, ?> params) throws Exception {
    JobExecution jobExecution =
        jobOperatorTestUtils.startJob(
            BatchUniqueParamsBuilder.toJobParameters(TEST_KEY_PREFIX, params));

    jobExecutions.add(jobExecution);

    return jobExecution;
  }

  protected abstract void execute() throws Exception;
}
