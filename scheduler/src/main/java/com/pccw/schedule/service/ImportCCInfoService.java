package com.pccw.schedule.service;

import com.pccw.common.model.AbstractResult;
import com.pccw.schedule.dto.BAMLCardType;
import com.pccw.schedule.dto.StaffCreditCardInfo;
import com.pccw.schedule.dto.report.ImportCCInfoJobReport;
import java.nio.file.Path;
import java.util.List;

public interface ImportCCInfoService {

  Path findLatestCSVFile(String csvFileLocation, String csvFileSuffix);

  void deleteOldCSVFile(String csvFileLocation, String csvFileSuffix);

  List<AbstractResult<StaffCreditCardInfo>> readCCInfoFromCSV(Path csvFilePath);

  ImportCCInfoJobReport saveOrUpdateCCInfo(
      List<AbstractResult<StaffCreditCardInfo>> results, Path csvFilePath);

  void sendReport(ImportCCInfoJobReport report, BAMLCardType cardType);

  void sendAlertEmail(BAMLCardType cardType, String text);
}
