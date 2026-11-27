package com.pccw.schedule.controller;

import com.pccw.schedule.dto.quartz.QuartzJob;
import com.pccw.schedule.service.QuartzJobService;
import java.util.Date;
import java.util.List;
import org.quartz.JobDataMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class QuartzJobManagementController {

  @Lazy @Autowired QuartzJobService quartzJobService;

  @PostMapping("triggers/{triggerName}/_unschedule")
  public ResponseEntity unschedule(@PathVariable("triggerName") String triggerName) {
    quartzJobService.unScheduleJobForTrigger(triggerName);
    return ResponseEntity.ok().build();
  }

  @PostMapping("triggers/{triggerName}/_pause")
  public ResponseEntity pause(@PathVariable("triggerName") String triggerName) {
    quartzJobService.pauseJobForTrigger(triggerName);
    return ResponseEntity.ok().build();
  }

  @PostMapping("triggers/{triggerName}/_resume")
  public ResponseEntity resume(@PathVariable("triggerName") String triggerName) {
    quartzJobService.resumeJobForTrigger(triggerName);
    return ResponseEntity.ok().build();
  }

  @DeleteMapping("jobs/{jobName}")
  public ResponseEntity delete(@PathVariable("jobName") String jobName) {
    quartzJobService.deleteJob(jobName);
    return ResponseEntity.ok().build();
  }

  @PutMapping("jobs/{jobName}")
  public ResponseEntity updateJob(
      @PathVariable("jobName") String jobName,
      @RequestParam("triggerName") String triggerName,
      @RequestParam("jobScheduleTime") @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
          Date jobScheduleTime,
      @RequestParam("cronExpression") String cronExpression) {
    quartzJobService.updateCronJob(jobName, triggerName, jobScheduleTime, cronExpression);
    return ResponseEntity.ok().build();
  }

  @GetMapping("jobs")
  public List<QuartzJob> getAllJobs() {
    return quartzJobService.getAllJobs();
  }

  @GetMapping("jobs/{jobName}")
  public QuartzJob getJob(@PathVariable("jobName") String jobName) {
    return quartzJobService.getJob(jobName);
  }

  @PostMapping("jobs/{jobName}/_start")
  public ResponseEntity startJobNow(
      @PathVariable("jobName") String jobName, @RequestBody(required = false) JobDataMap dataMap) {
    quartzJobService.startJobNow(jobName, dataMap);
    return ResponseEntity.ok().build();
  }
}
