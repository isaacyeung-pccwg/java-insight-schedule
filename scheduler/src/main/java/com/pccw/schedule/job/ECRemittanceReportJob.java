package com.pccw.schedule.job;

import static com.pccw.schedule.dto.report.Constants.JOB_COMPLETED_MESSAGE;
import static com.pccw.schedule.dto.report.Constants.TARGET_REPORT_DATE_KEY;

import com.pccw.schedule.dto.report.RemittanceReport;
import com.pccw.schedule.service.ReportService;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;
import org.quartz.Job;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ECRemittanceReportJob implements Job {

  private Logger log = LoggerFactory.getLogger(getClass());

  @Autowired private ReportService reportService;

  @Override
  public void execute(JobExecutionContext context) throws JobExecutionException {
    log.info(
        "Job ** {} ** fired @ {}",
        context.getJobDetail().getKey().getName(),
        context.getFireTime());

    // http://www.quartz-scheduler.org/documentation/best-practices.html
    // A Job’s execute method should contain a try-catch block that handles all possible exceptions.
    try {
      String targetDateString =
          context.getMergedJobDataMap() == null
              ? null
              : context.getMergedJobDataMap().getString(TARGET_REPORT_DATE_KEY);
      LocalDate date =
          targetDateString != null
              ? LocalDate.parse(targetDateString)
              : null;
      log.info("target date = {}", date);
      List<RemittanceReport> reports = reportService.generateReportDataOnProcessDate(date);

      reports.forEach(reportService::buildRemittanceReport);

      List<File> controlReports =
          reports.stream().map(reportService::buildControlReport).collect(Collectors.toList());

      reportService.sendReport(controlReports);
    } catch (Exception e) {
      log.error("Unexpected error occurred while running report job {}", e.getMessage(), e);
    }

    log.info(JOB_COMPLETED_MESSAGE + " Next report job scheduled @ {}", context.getNextFireTime());
  }
}
