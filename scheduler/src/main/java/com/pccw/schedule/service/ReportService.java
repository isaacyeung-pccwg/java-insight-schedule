package com.pccw.schedule.service;

import com.pccw.schedule.dto.report.RemittanceReport;
import java.io.File;
import java.time.LocalDate;
import java.util.List;
import org.springframework.lang.Nullable;

public interface ReportService {

  File buildRemittanceReport(RemittanceReport remittanceReport);

  File buildControlReport(RemittanceReport controlReport);

  List<RemittanceReport> generateReportDataOnProcessDate(@Nullable LocalDate date);

  void sendReport(List<File> reports);
}
