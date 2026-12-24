package dev.teamuts.payment.batch.job;

import dev.teamuts.payment.PaymentBatchTestConfig;
import dev.teamuts.payment.persistence.config.EmbeddedRedisConfig;
import dev.teamuts.shared.batch.BatchUniqueParamsBuilder;
import dev.teamuts.shared.utils.AppTimeUtils;
import java.util.Map;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.test.JobOperatorTestUtils;
import org.springframework.batch.test.JobRepositoryTestUtils;
import org.springframework.batch.test.JobScopeTestExecutionListener;
import org.springframework.batch.test.MetaDataInstanceFactory;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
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

  @Autowired private JobOperatorTestUtils jobOperatorTestUtils;

  @BeforeAll
  static void setUp() {
    AppTimeUtils.setDefaultTimezone();
  }

  @BeforeEach
  void tearDown() {
    jobRepositoryTestUtils.removeJobExecutions();
  }

  protected abstract void execute() throws Exception;

  protected JobExecution launchJob(Map<String, ?> params) throws Exception {
    return jobOperatorTestUtils.startJob(
        BatchUniqueParamsBuilder.toJobParameters(TEST_KEY_PREFIX, params));
  }

  /**
   * To prevent test batch job from duplicate execution.<br>
   * {@link JobScopeTestExecutionListener}
   */
  protected JobExecution getJobExecution() {
    return MetaDataInstanceFactory.createJobExecution();
  }
}
