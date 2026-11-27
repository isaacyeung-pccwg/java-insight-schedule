package com.pccw.schedule;

import static com.pccw.schedule.dto.report.Constants.JOB_COMPLETED_MESSAGE;
import static com.pccw.schedule.dto.report.Constants.LAST_MODIFIED_DATE;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.parallel.ExecutionMode.CONCURRENT;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.quartz.CronScheduleBuilder.cronSchedule;
import static org.quartz.TriggerBuilder.newTrigger;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Appender;
import com.pccw.common.dto.email.EmailRequest;
import com.pccw.common.service.EmailService;
import com.pccw.schedule.dao.InsightDao;
import com.pccw.schedule.exception.QuartzException;
import com.pccw.schedule.helper.TestJob;
import com.pccw.schedule.service.QuartzJobService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.apache.commons.lang3.time.DateUtils;
import org.awaitility.Awaitility;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.quartz.CronTrigger;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.TriggerKey;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockReset;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@Execution(CONCURRENT)
@ActiveProfiles("integration-test")
class QuartzSchedulerIT {

  @Autowired Scheduler scheduler;

  @Autowired QuartzJobService quartzJobService;

  @Autowired InsightDao insightDao;

  @Value("${report.job.name}")
  private String reportJobName;

  @Value("${import.cc.job.name}")
  private String importCCJobName;

  @Value("${report.files.location}")
  private String reportFileLocation;

  @SpyBean(reset = MockReset.BEFORE)
  private EmailService emailService;

  @Mock private Appender<ILoggingEvent> appender;

  private Logger log = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);

//  @Test
  void test_import_cc_job() throws Exception {
    ArgumentCaptor<ILoggingEvent> loggingEventCaptor = ArgumentCaptor.forClass(ILoggingEvent.class);
    log.addAppender(appender);

    final JobKey jobKey = JobKey.jobKey(importCCJobName);

    JobDetail jobDetail = scheduler.getJobDetail(jobKey);
    jobDetail.getJobDataMap().clear();
    scheduler.addJob(jobDetail, true);

    Path source =
        new ClassPathResource("/PCCW1001429_20190117000000.csv")
            .getFile()
            .toPath()
            .toAbsolutePath();
    Path target = Paths.get(reportFileLocation).resolve(source.toFile().getName());
    Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);

    ArgumentCaptor<EmailRequest> captor = ArgumentCaptor.forClass(EmailRequest.class);

    scheduler.triggerJob(jobKey);

    verifyJobCompleted(loggingEventCaptor);

    Awaitility.await()
        .atMost(10, TimeUnit.SECONDS)
        .untilAsserted(
            () ->
                assertThat(
                    scheduler.getJobDetail(jobKey).getJobDataMap(),
                    hasKey("pccw1001429" + LAST_MODIFIED_DATE)));

    verify(emailService, atLeastOnce()).sendEmail(captor.capture());

    assertThat(
        captor.getAllValues().stream().map(EmailRequest::getText).collect(Collectors.toList()),
        everyItem(
            not(
                equalTo(
                    "The CSV file content for TECard hasn't changed since the last time it was used"))));

    Awaitility.await()
        .atMost(10, TimeUnit.SECONDS)
        .untilAsserted(
            () ->
                assertThat(
                    scheduler.getJobDetail(jobKey).getJobDataMap(),
                    hasKey("pccw1001429" + LAST_MODIFIED_DATE)));

    Mockito.reset(appender, emailService);
    loggingEventCaptor = ArgumentCaptor.forClass(ILoggingEvent.class);
    // run job again, it will send out an alert email saying file content hasn't changed since last
    // time you used it
    captor = ArgumentCaptor.forClass(EmailRequest.class);
    scheduler.triggerJob(jobKey);

    verifyJobCompleted(loggingEventCaptor);

    verify(emailService, atLeastOnce()).sendEmail(captor.capture());

    assertThat(
        captor.getValue().getText(),
        equalTo("The CSV file content for TECard hasn't changed since the last time it was used"));
  }

//  @Test
  void test_report_files_are_generated_successfully() throws SchedulerException {
    ArgumentCaptor<ILoggingEvent> loggingEventCaptor = ArgumentCaptor.forClass(ILoggingEvent.class);
    log.addAppender(appender);

    scheduler.triggerJob(JobKey.jobKey(reportJobName));

    verifyJobCompleted(loggingEventCaptor);
  }

  private void verifyJobCompleted(ArgumentCaptor<ILoggingEvent> loggingEventCaptor) {
    Awaitility.await()
        .atMost(30, TimeUnit.SECONDS)
        .untilAsserted(
            () -> {
              verify(appender, atLeastOnce()).doAppend(loggingEventCaptor.capture());
              List<String> messages =
                  loggingEventCaptor.getAllValues().stream()
                      .map(ILoggingEvent::getMessage)
                      .collect(Collectors.toList());

              assertThat(messages, hasItem(containsString(JOB_COMPLETED_MESSAGE)));
            });
  }

//  @Test
  void test_job_operations() throws Exception {

    String testJobName = "testJobName";
    String testTriggerName = "testTrigger";
    TriggerKey triggerKey = TriggerKey.triggerKey(testTriggerName);

    JobDetail job =
        JobBuilder.newJob().ofType(TestJob.class).withIdentity(testJobName).storeDurably().build();

    Trigger trigger =
        newTrigger()
            .withIdentity(testTriggerName)
            .startNow()
            .withSchedule(cronSchedule("0 5 0 1/1 * ? * "))
            .build();

    Set<Trigger> triggers = new HashSet<>();
    triggers.add(trigger);
    scheduler.scheduleJob(job, triggers, true);

    Date now = new Date();
    String cronExpression = "0/10 0 0 ? * * *";
    quartzJobService.updateCronJob(testJobName, testTriggerName, now, cronExpression);

    Trigger neWTrigger = scheduler.getTrigger(triggerKey);
    assertThat(
        DateUtils.truncatedCompareTo(neWTrigger.getStartTime(), now, Calendar.SECOND), equalTo(0));
    assertThat(((CronTrigger) neWTrigger).getCronExpression(), equalTo(cronExpression));

    scheduler.triggerJob(JobKey.jobKey(testJobName));
    Awaitility.await()
        .atMost(5, TimeUnit.SECONDS)
        .pollInSameThread()
        .until(() -> quartzJobService.getJob(testJobName).isRunning());

    assertThat(scheduler.getTriggerState(triggerKey), equalTo(Trigger.TriggerState.NORMAL));

    quartzJobService.pauseJobForTrigger(testTriggerName);

    assertThat(scheduler.getTriggerState(triggerKey), equalTo(Trigger.TriggerState.PAUSED));

    assertThat(quartzJobService.getJob(testJobName), notNullValue());

    quartzJobService.resumeJobForTrigger(testTriggerName);

    assertThat(scheduler.getTriggerState(triggerKey), equalTo(Trigger.TriggerState.NORMAL));
    assertThat(
        quartzJobService.getAllJobs().stream().anyMatch(x -> x.getJobName().equals(testJobName)),
        is(true));

    Awaitility.await()
        .atMost(5, TimeUnit.SECONDS)
        .pollInSameThread()
        .until(() -> !quartzJobService.getJob(testJobName).isRunning());

    assertThat(quartzJobService.stopJob(testJobName), Matchers.is(false));

    assertThat(quartzJobService.unScheduleJobForTrigger(testTriggerName), is(true));
    assertThat(quartzJobService.deleteJob(testJobName), is(true));

    assertThrows(QuartzException.class, () -> quartzJobService.getJob(testJobName));
  }
}
