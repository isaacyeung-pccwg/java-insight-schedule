package com.pccw.schedule.job;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pccw.schedule.dto.report.RemittanceReport;
import com.pccw.schedule.factory.TestReportFactory;
import com.pccw.schedule.service.ReportService;
import java.io.File;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import org.apache.commons.lang3.time.DateUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.quartz.JobBuilder;
import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;

@ExtendWith(MockitoExtension.class)
class ECRemittanceReportJobTest {

  @InjectMocks
  private ECRemittanceReportJob reportJob;

  @Mock
  private ReportService reportService;

  @Mock
  private JobExecutionContext jobExecutionContext;

  private Date now = new Date();

  @BeforeEach
  void init() {
    when(jobExecutionContext.getJobDetail())
        .thenReturn(
            JobBuilder.newJob().ofType(ECRemittanceReportJob.class).withIdentity("test").build());
    when(jobExecutionContext.getFireTime()).thenReturn(now);
    when(jobExecutionContext.getNextFireTime()).thenReturn(DateUtils.addDays(now, 1));
  }

//  @Test
  void execute_no_report() throws JobExecutionException {

    when(reportService.generateReportDataOnProcessDate(null)).thenReturn(Collections.emptyList());

    reportJob.execute(jobExecutionContext);

    verify(reportService, times(0)).sendReport(anyList());
  }

//  @Test
  void execute_with_report() throws Exception {

    File tmpFile = File.createTempFile("Test-", "");
    tmpFile.deleteOnExit();
    RemittanceReport report = TestReportFactory.createControlReport();
    when(reportService.generateReportDataOnProcessDate(null))
        .thenReturn(Collections.singletonList(report));
    when(reportService.buildControlReport(report)).thenReturn(tmpFile);

    reportJob.execute(jobExecutionContext);

    ArgumentCaptor<List<File>> captor = ArgumentCaptor.forClass(List.class);

    verify(reportService, times(0)).sendReport(captor.capture());
  }
}
