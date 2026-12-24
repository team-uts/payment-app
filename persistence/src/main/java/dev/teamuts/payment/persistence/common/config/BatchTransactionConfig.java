package dev.teamuts.payment.persistence.common.config;

import static dev.teamuts.payment.persistence.common.constant.DataSourceConstants.BATCH_DATA_SOURCE;
import static dev.teamuts.payment.persistence.common.constant.DataSourceConstants.SOURCE_DATA_SOURCE;
import static dev.teamuts.shared.data.constant.TransactionConstants.BATCH_TRANSACTION_MANAGER;

import dev.teamuts.shared.batch.BatchJobFactory;
import dev.teamuts.shared.config.AppProfile;
import javax.sql.DataSource;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.batch.jdbc.autoconfigure.BatchDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.datasource.DelegatingDataSource;
import org.springframework.jdbc.support.JdbcTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration(proxyBeanMethods = false)
@Profile(AppProfile.BATCH)
public class BatchTransactionConfig {
  @Bean(name = BATCH_DATA_SOURCE, defaultCandidate = false)
  @BatchDataSource
  DataSource batchDataSource(@Qualifier(SOURCE_DATA_SOURCE) DataSource sourceDataSource) {
    return new DelegatingDataSource(sourceDataSource);
  }

  @Bean(name = BATCH_TRANSACTION_MANAGER, defaultCandidate = false)
  public PlatformTransactionManager batchTransactionManager(
      @Qualifier(BATCH_DATA_SOURCE) DataSource batchDataSource) {
    return new JdbcTransactionManager(batchDataSource);
  }

  @Bean
  public BatchJobFactory batchJobFactory(
      JobRepository jobRepository,
      @Qualifier(BATCH_TRANSACTION_MANAGER) PlatformTransactionManager transactionManager) {
    return new BatchJobFactory(jobRepository, transactionManager);
  }
}
