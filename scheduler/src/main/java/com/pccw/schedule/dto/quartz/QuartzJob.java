package com.pccw.schedule.dto.quartz;

import java.util.List;
import java.util.Map;

public class QuartzJob {

  private String jobName;
  private Boolean running;
  private Map<String, Object> jobData;
  private List<QuartzCronTrigger> triggers;

  public Map<String, Object> getJobData() {
    return jobData;
  }

  public String getJobName() {
    return jobName;
  }

  public Boolean isRunning() {
    return running;
  }

  public List<QuartzCronTrigger> getTriggers() {
    return triggers;
  }

  public static final class QuartzJobBuilder {

    private String jobName;
    private Boolean running;
    private Map<String, Object> jobData;
    private List<QuartzCronTrigger> triggers;

    private QuartzJobBuilder() {}

    public static QuartzJobBuilder aQuartzJob() {
      return new QuartzJobBuilder();
    }

    public QuartzJobBuilder withJobName(String jobName) {
      this.jobName = jobName;
      return this;
    }

    public QuartzJobBuilder withRunning(Boolean running) {
      this.running = running;
      return this;
    }

    public QuartzJobBuilder withJobData(Map<String, Object> jobData) {
      this.jobData = jobData;
      return this;
    }

    public QuartzJobBuilder withTriggers(List<QuartzCronTrigger> triggers) {
      this.triggers = triggers;
      return this;
    }

    public QuartzJob build() {
      QuartzJob quartzJob = new QuartzJob();
      quartzJob.jobData = this.jobData;
      quartzJob.triggers = this.triggers;
      quartzJob.jobName = this.jobName;
      quartzJob.running = this.running;
      return quartzJob;
    }
  }
}
