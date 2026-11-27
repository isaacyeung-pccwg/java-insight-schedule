package com.pccw.schedule.helper;

import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// long running job for testing purpose
public class TestJob implements Job {

  private Logger log = LoggerFactory.getLogger(getClass());

  @Override
  public void execute(JobExecutionContext context) throws JobExecutionException {

    log.info("Start executing test job...");
    try {
      Thread.sleep(2000);
    } catch (InterruptedException e) {

    }

    log.info("Test job completed...");
  }
}
