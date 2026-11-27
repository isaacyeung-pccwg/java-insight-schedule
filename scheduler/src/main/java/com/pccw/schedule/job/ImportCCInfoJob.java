package com.pccw.schedule.job;

import static com.pccw.schedule.dto.report.Constants.JOB_COMPLETED_MESSAGE;
import static com.pccw.schedule.dto.report.Constants.LAST_MODIFIED_DATE;
import static com.pccw.schedule.dto.report.Constants.PURCHASE_CARD_TYPE_FILE_NAME;
import static com.pccw.schedule.dto.report.Constants.TE_CARD_TYPE_FILE_NAME;

import com.pccw.common.exception.BadFileException;
import com.pccw.common.model.AbstractResult;
import com.pccw.schedule.dto.BAMLCardType;
import com.pccw.schedule.dto.StaffCreditCardInfo;
import com.pccw.schedule.dto.report.ImportCCInfoJobReport;
import com.pccw.schedule.service.ImportCCInfoService;
import com.pccw.schedule.util.ImportCCJobUtil;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import org.quartz.DisallowConcurrentExecution;
import org.quartz.Job;
import org.quartz.JobDataMap;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.quartz.PersistJobDataAfterExecution;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@PersistJobDataAfterExecution
@DisallowConcurrentExecution
public class ImportCCInfoJob implements Job {

  private Logger log = LoggerFactory.getLogger(getClass());

  @Autowired private ImportCCInfoService importCCInfoService;

  @Value("${report.files.location}")
  private String reportFileLocation;

  @Value("${import.cc.job.checkmodifiedtime:true}")
  private boolean checkModifiedTime;

  @Override
  public void execute(JobExecutionContext context) throws JobExecutionException {
    log.info(
        "Job ** {} ** fired @ {}",
        context.getJobDetail().getKey().getName(),
        context.getFireTime());

    executeJobForCardType(PURCHASE_CARD_TYPE_FILE_NAME, context);

    executeJobForCardType(TE_CARD_TYPE_FILE_NAME, context);

    log.info(JOB_COMPLETED_MESSAGE + " Next report job scheduled @ {}", context.getNextFireTime());
  }

  private void executeJobForCardType(String csvFileSuffix, JobExecutionContext context) {
    try {
      log.debug("Start executing job for file {}", csvFileSuffix);

      JobDataMap dataMap = context.getMergedJobDataMap();
      String lastModifiedDateKey = csvFileSuffix + LAST_MODIFIED_DATE;
      BAMLCardType cardType = ImportCCJobUtil.getCardTypeByFileName(csvFileSuffix);

      log.debug("Last {} file modified date: {}", cardType, dataMap.get(lastModifiedDateKey));

      Path filePath = findLatestCSVFile(csvFileSuffix);

      if (filePath == null) {
        importCCInfoService.sendAlertEmail(
            cardType,
            "No CSV file downloaded from BAML for "
                + cardType
                + ". <p><h4 color=\"red\">*Program Admin in PCCW Global, please check if the \"PCCW Listing Report\" in GRAM is up-to-date or follow up with BAML.</h4>\r\n"
                + "\r\n"
                + "");
      } else if (checkModifiedTime
          && dataMap.containsKey(lastModifiedDateKey)
          && dataMap
              .get(lastModifiedDateKey)
              .equals(ImportCCJobUtil.getFileModifiedDateTime(filePath).toLocalDate().toString())) {

        log.debug(
            "File {} modifiied time is {},not modified comparing to {} ",
            filePath,
            ImportCCJobUtil.getFileModifiedDateTime(filePath).toLocalDate().toString(),
            dataMap.get(lastModifiedDateKey));
        importCCInfoService.sendAlertEmail(
            cardType,
            "The CSV file content for "
                + cardType
                + " hasn't changed since the last time it was used");

      } else {
        List<AbstractResult<StaffCreditCardInfo>> result =
            importCCInfoService.readCCInfoFromCSV(filePath);

        ImportCCInfoJobReport report = importCCInfoService.saveOrUpdateCCInfo(result, filePath);

        importCCInfoService.sendReport(report, cardType);

        // http://www.quartz-scheduler.org/documentation/best-practices#jobdatamap-tips
        // Only store primitives or strings in job data map
        context
            .getJobDetail()
            .getJobDataMap()
            .put(
                csvFileSuffix + LAST_MODIFIED_DATE,
                ImportCCJobUtil.getFileModifiedDateTime(filePath).toLocalDate().toString());

        // after successful import ,delete the file
        Files.deleteIfExists(filePath);

        log.debug(
            "File {} deleted at {} after successful import",
            filePath.getFileName(),
            LocalDateTime.now());

        log.debug("Job for {} completed at {}", cardType, LocalDateTime.now());
      }

      // delete all the old pccw files
      importCCInfoService.deleteOldCSVFile(reportFileLocation, csvFileSuffix);

    } catch (Exception e) {
      log.error("Unexpected error occurred while running import CC info job {}", e.getMessage(), e);
    }
  }

  // we don't want nested try catch, so put it in a separate method to make code more readable
  private Path findLatestCSVFile(String csvFileSuffix) {
    Path filePath = null;
    try {
      filePath = importCCInfoService.findLatestCSVFile(reportFileLocation, csvFileSuffix);
    } catch (BadFileException e) {
      log.error(e.getMessage());
    }
    return filePath;
  }
}
