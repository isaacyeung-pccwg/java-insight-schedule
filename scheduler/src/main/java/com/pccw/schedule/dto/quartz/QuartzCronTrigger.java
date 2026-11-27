package com.pccw.schedule.dto.quartz;

import org.quartz.impl.triggers.CronTriggerImpl;

public class QuartzCronTrigger extends CronTriggerImpl {

  private TriggerState state;

  public TriggerState getState() {
    return state;
  }

  public void setState(TriggerState state) {
    this.state = state;
  }
}
