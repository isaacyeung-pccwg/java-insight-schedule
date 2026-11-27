package com.pccw.schedule.service.impl;

import static org.quartz.CronScheduleBuilder.cronSchedule;
import static org.quartz.TriggerBuilder.newTrigger;

import com.pccw.schedule.dto.quartz.QuartzCronTrigger;
import com.pccw.schedule.dto.quartz.QuartzJob;
import com.pccw.schedule.exception.QuartzException;
import com.pccw.schedule.service.QuartzJobService;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.TriggerKey;
import org.quartz.impl.matchers.GroupMatcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

@Service
public class QuartzJobServiceImpl implements QuartzJobService {

  private Logger log = LoggerFactory.getLogger(getClass());

  private Scheduler scheduler;

  @Lazy
  @Autowired
  public QuartzJobServiceImpl(Scheduler scheduler) {
    this.scheduler = scheduler;
  }

  @Override
  public void startJobNow(String jobName, JobDataMap jobDataMap) {
    try {
      scheduler.triggerJob(JobKey.jobKey(jobName), jobDataMap);
      log.info("{} started successfully with data map {}", jobName, jobDataMap);
    } catch (SchedulerException e) {
      throw new QuartzException(
          "SchedulerException while start job with key:" + jobName + ":" + e.getMessage(), e);
    }
  }

  @Override
  public void updateCronJob(String jobKey, String triggerKey, Date date, String cronExpression) {
    try {
      Trigger newTrigger =
          newTrigger()
              .withIdentity(TriggerKey.triggerKey(triggerKey))
              .withSchedule(cronSchedule(cronExpression))
              .startAt(date)
              .forJob(JobKey.jobKey(jobKey))
              .build();

      Date dt = scheduler.rescheduleJob(TriggerKey.triggerKey(triggerKey), newTrigger);
      log.info("{} rescheduled successfully for at {}", newTrigger.getKey(), dt);
    } catch (Exception e) {
      throw new QuartzException(
          "SchedulerException while updating cron job with key :"
              + triggerKey
              + " message :"
              + e.getMessage(),
          e);
    }
  }

  @Override
  public boolean unScheduleJobForTrigger(String triggerName) {
    try {
      boolean status = scheduler.unscheduleJob(TriggerKey.triggerKey(triggerName));
      log.info(
          "Trigger associated with triggerKey : {}  unscheduled with status : {}",
          triggerName,
          status);
      return status;
    } catch (SchedulerException e) {
      throw new QuartzException(
          "SchedulerException while unschedule job with triggerName :"
              + triggerName
              + " message :"
              + e.getMessage(),
          e);
    }
  }

  @Override
  public boolean deleteJob(String jobKey) {
    try {
      boolean status = scheduler.deleteJob(JobKey.jobKey(jobKey));
      log.info("Job with jobKey : {} deleted with status : {}", jobKey, status);
      return status;
    } catch (SchedulerException e) {
      throw new QuartzException(
          "SchedulerException while deleting job with key :"
              + jobKey
              + " message :"
              + e.getMessage(),
          e);
    }
  }

  @Override
  public void pauseJobForTrigger(String triggerName) {
    try {
      scheduler.pauseTrigger(TriggerKey.triggerKey(triggerName));
      log.info("Job associated with Trigger {} paused successfully.", triggerName);
    } catch (SchedulerException e) {
      throw new QuartzException(
          "SchedulerException while pausing job with key :"
              + triggerName
              + " message :"
              + e.getMessage(),
          e);
    }
  }

  @Override
  public void resumeJobForTrigger(String triggerName) {
    try {
      scheduler.resumeTrigger(TriggerKey.triggerKey(triggerName));
      log.info("Job associated with Trigger {} resumed successfully.", triggerName);
    } catch (SchedulerException e) {
      throw new QuartzException(
          "SchedulerException while resuming job with key :"
              + triggerName
              + " message :"
              + e.getMessage(),
          e);
    }
  }

  @Override
  public List<QuartzJob> getAllJobs() {
    List<QuartzJob> list = new ArrayList<>();
    try {
      for (JobKey jobKey : scheduler.getJobKeys(GroupMatcher.anyJobGroup())) {
        list.add(
            QuartzJob.QuartzJobBuilder.aQuartzJob()
                .withJobName(jobKey.getName())
                .withRunning(isJobRunning(jobKey.getName()))
                .withTriggers(getTriggersAndTriggerState(jobKey.getName()))
                .build());
      }
    } catch (SchedulerException e) {
      throw new QuartzException(
          "SchedulerException while fetching all jobs. error message :" + e.getMessage(), e);
    }
    return list;
  }

  @Override
  public QuartzJob getJob(String jobKey) {
    try {
      if (!scheduler.checkExists(JobKey.jobKey(jobKey))) {
        throw new QuartzException("Job with key " + jobKey + " doesn't exist");
      }
      return QuartzJob.QuartzJobBuilder.aQuartzJob()
          .withJobName(jobKey)
          .withJobData(scheduler.getJobDetail(JobKey.jobKey(jobKey)).getJobDataMap())
          .withRunning(isJobRunning(jobKey))
          .withTriggers(getTriggersAndTriggerState(jobKey))
          .build();
    } catch (SchedulerException e) {
      throw new QuartzException(e.getMessage(), e);
    }
  }

  private List<QuartzCronTrigger> getTriggersAndTriggerState(String jobKey)
      throws SchedulerException {
    return scheduler.getTriggersOfJob(JobKey.jobKey(jobKey)).stream()
        .map(
            trigger -> {
              QuartzCronTrigger quartzCronTrigger = new QuartzCronTrigger();
              BeanUtils.copyProperties(trigger, quartzCronTrigger);
              try {
                quartzCronTrigger.setState(scheduler.getTriggerState(trigger.getKey()));
              } catch (SchedulerException e) {
                throw new QuartzException("Error getting state for trigger:" + trigger.getKey(), e);
              }

              return quartzCronTrigger;
            })
        .collect(Collectors.toList());
  }

  private boolean isJobRunning(String jobKey) {
    boolean running = false;
    try {
      List<JobExecutionContext> currentJobs = scheduler.getCurrentlyExecutingJobs();
      if (currentJobs != null) {
        running =
            currentJobs.stream()
                .anyMatch(x -> x.getJobDetail().getKey().equals(JobKey.jobKey(jobKey)));
      }
    } catch (SchedulerException e) {
      throw new QuartzException(
          "SchedulerException while checking job with key :"
              + jobKey
              + " is running. error message :"
              + e.getMessage(),
          e);
    }
    return running;
  }

  @Override
  public boolean stopJob(String jobKey) {
    boolean success;
    try {
      success = scheduler.interrupt(JobKey.jobKey(jobKey));
    } catch (SchedulerException e) {
      throw new QuartzException(
          "SchedulerException while stopping job. error message :" + e.getMessage());
    }
    return success;
  }
}
