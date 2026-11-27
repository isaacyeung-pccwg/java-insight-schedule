package com.pccw.schedule.config;

import static com.pccw.common.service.CommonConstant.TIMEZONE_ID;

import com.pccw.schedule.job.ECRemittanceReportJob;
import com.pccw.schedule.job.ImportCCInfoJob;
import java.util.Objects;
import java.util.TimeZone;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.quartz.SchedulerFactoryBeanCustomizer;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.quartz.CronTriggerFactoryBean;
import org.springframework.scheduling.quartz.JobDetailFactoryBean;

@Configuration
public class QuartzConfig {

  @Value("${report.job.cron.expression}")
  private String cronExpression;

  @Value("${report.job.name}")
  private String reportJobName;

  @Value("${import.cc.job.cron.expression}")
  private String importCCJobCronExpression;

  @Value("${import.cc.job.name}")
  private String importCCJobName;

  @Bean
  public SchedulerFactoryBeanCustomizer schedulerFactoryBeanCustomizer(
      DataSource dataSource, ApplicationContext applicationContext) {
    return bean -> {
      bean.setDataSource(dataSource);
      bean.setTriggers(
          remittanceReportJobTriggerFactory().getObject(),
          importCCInfoJobTriggerFactory().getObject());
      AutoWiringSpringBeanJobFactory jobFactory = new AutoWiringSpringBeanJobFactory();
      jobFactory.setApplicationContext(applicationContext);
      bean.setJobFactory(jobFactory);
    };
  }

  @Bean
  public JobDetailFactoryBean remittanceReportJobFactory() {
    JobDetailFactoryBean jobDetailFactory = new JobDetailFactoryBean();
    jobDetailFactory.setJobClass(ECRemittanceReportJob.class);
    jobDetailFactory.setName(reportJobName);
    jobDetailFactory.setDurability(true);
    jobDetailFactory.setRequestsRecovery(true);
    return jobDetailFactory;
  }

  @Bean
  public CronTriggerFactoryBean remittanceReportJobTriggerFactory() {
    CronTriggerFactoryBean cronTriggerFactoryBean = new CronTriggerFactoryBean();
    cronTriggerFactoryBean.setName(reportJobName);
    cronTriggerFactoryBean.setJobDetail(
        Objects.requireNonNull(
            remittanceReportJobFactory().getObject(),
            "remittanceReportJobFactory instance shouldn't be null"));
    cronTriggerFactoryBean.setTimeZone(TimeZone.getTimeZone(TIMEZONE_ID));
    cronTriggerFactoryBean.setCronExpression(cronExpression);

    return cronTriggerFactoryBean;
  }

  @Bean
  public JobDetailFactoryBean importCCInfoJobFactory() {
    JobDetailFactoryBean jobDetailFactory = new JobDetailFactoryBean();
    jobDetailFactory.setJobClass(ImportCCInfoJob.class);
    jobDetailFactory.setName(importCCJobName);
    jobDetailFactory.setDurability(true);
    jobDetailFactory.setRequestsRecovery(true);
    return jobDetailFactory;
  }

  @Bean
  public CronTriggerFactoryBean importCCInfoJobTriggerFactory() {
    CronTriggerFactoryBean cronTriggerFactoryBean = new CronTriggerFactoryBean();
    cronTriggerFactoryBean.setName(importCCJobName);
    cronTriggerFactoryBean.setJobDetail(
        Objects.requireNonNull(
            importCCInfoJobFactory().getObject(),
            "importCCInfoJobFactory instance shouldn't be null"));
    cronTriggerFactoryBean.setTimeZone(TimeZone.getTimeZone(TIMEZONE_ID));
    cronTriggerFactoryBean.setCronExpression(importCCJobCronExpression);

    return cronTriggerFactoryBean;
  }
}
