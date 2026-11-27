package com.pccw.schedule.service;

import com.pccw.schedule.dto.quartz.QuartzJob;
import java.util.Date;
import java.util.List;
import org.quartz.JobDataMap;

public interface QuartzJobService {

  void startJobNow(String jobName, JobDataMap jobDataMap);

  void updateCronJob(String triggerKey, String jobKey, Date date, String cronExpression);

  boolean unScheduleJobForTrigger(String triggerName);

  boolean deleteJob(String jobName);

  void pauseJobForTrigger(String triggerName);

  void resumeJobForTrigger(String triggerName);

  List<QuartzJob> getAllJobs();

  QuartzJob getJob(String jobKey);

  boolean stopJob(String jobName);
}
