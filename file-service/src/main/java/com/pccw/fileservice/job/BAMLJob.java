package com.pccw.fileservice.job;

import com.pccw.common.service.CommonConstant;
import com.pccw.fileservice.service.BAMLService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BAMLJob {

  private Logger log = LoggerFactory.getLogger(getClass());

  private final BAMLService bamlService;

  @Autowired
  public BAMLJob(BAMLService bamlService) {
    this.bamlService = bamlService;
  }

  @Scheduled(cron = "${baml.upload.job.cron.expression}", zone = CommonConstant.TIMEZONE_ID)
  public void scheduleUploadJob() {
    log.info("Upload job triggered ...");
    bamlService.uploadReportsToBAML();
    log.info("Upload job completed ...");
  }

  @Scheduled(cron = "${baml.download.job.cron.expression}", zone = CommonConstant.TIMEZONE_ID)
  public void scheduleDownloadJob() {
    log.info("Download job triggered ...");
    bamlService.downloadCSVFromBAML();
    log.info("Download job completed ...");
  }
}
