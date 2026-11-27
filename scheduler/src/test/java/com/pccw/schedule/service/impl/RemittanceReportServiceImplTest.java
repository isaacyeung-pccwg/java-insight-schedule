package com.pccw.schedule.service.impl;

import com.pccw.common.dto.email.EmailRequest;
import com.pccw.common.dto.email.RecipientGroup;
import com.pccw.common.service.EmailService;
import com.pccw.common.service.cryptography.DecryptionService;
import com.pccw.common.service.cryptography.impl.DecryptionServiceImpl;
import com.pccw.schedule.dao.InsightDao;
import com.pccw.schedule.dto.Disbursement;
import com.pccw.schedule.dto.report.RemittanceReport;
import com.pccw.schedule.factory.TestReportFactory;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.ReflectionUtils;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.pccw.schedule.dto.report.Constants.REPORT_FILENAME_DATEFORMAT;
import static com.pccw.schedule.dto.report.Constants.REPORT_FILE_NAME_PREFIX;
import static com.pccw.schedule.factory.TestReportFactory.*;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.everyItem;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RemittanceReportServiceImplTest {

  @InjectMocks private ReportServiceImpl reportService;

  @Mock private InsightDao insightDao;

  @Mock private EmailService emailService;

  private String key = RandomStringUtils.randomAlphanumeric(16);

  private String testRecipientAddress = "test@test.com";

  @BeforeEach
  void setUp() {
    Field field = ReflectionUtils.findField(ReportServiceImpl.class, "reportFileLocation");
    ReflectionUtils.makeAccessible(field);
    ReflectionUtils.setField(field, reportService, ".");

    Field encryptKey = ReflectionUtils.findField(ReportServiceImpl.class, "encryptKey");
    ReflectionUtils.makeAccessible(encryptKey);
    ReflectionUtils.setField(encryptKey, reportService, key);
  }

//  @Test
  void buildRemittanceReport() throws Exception {

    File reportFile =
        reportService.buildRemittanceReport(TestReportFactory.createRemittanceReport());
    reportFile.deleteOnExit();

    DecryptionService decryptionService = new DecryptionServiceImpl();
    File decryptedFile = decryptionService.decryptFile(reportFile, key);
    decryptedFile.deleteOnExit();

    assertThat(
        FileUtils.readFileToString(decryptedFile, "UTF-8"),
        equalTo(
            "00"
                + LocalDate.now().format(REPORT_FILENAME_DATEFORMAT)
                + "8CXHKD\n"
                + "10-000000423271111222233334444\n"
                + "10-000042327001111222233334445\n"
                + "990000000000004275027000002"));
  }

  @Test
  void buildControlReport() throws IOException {

    File reportFile = reportService.buildControlReport(TestReportFactory.createControlReport());
    reportFile.deleteOnExit();

    List<String> lines = Files.readAllLines(reportFile.toPath());

    assertAll(
        "",
        () -> assertThat(reportFile.exists(), is(true)),
        () ->
            assertThat(
                reportFile.getName(),
                equalTo(
                    REPORT_FILE_NAME_PREFIX
                        + TEST_CURRENCY_CODE
                        + "_ARM8CX_GBU_"
                        + TEST_COMPANY_CODE
                        + TEST_DISBURSEMENT_ID
                        + "_ControlRpt_"
                        + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
                        + ".csv")),
        () -> assertThat(lines, hasSize(15)),
        () -> assertThat(lines, everyItem(notNullValue(String.class))),
        () -> assertThat(lines, hasItem(containsString("###########34445"))));
  }

  @Test
  void buildControlReport_badData() {
    assertThrows(
        IllegalArgumentException.class,
        () -> reportService.buildControlReport(RemittanceReport.Builder.aReport().build()));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            reportService.buildControlReport(
                RemittanceReport.Builder.aReport().withCurrencyCode(TEST_CURRENCY_CODE).build()));
  }

//  @Test
  void generateReportData() {
    final String testCompany2Code = "020";

    when(insightDao.getECsUsingTEOrPurchaseCardOnProcessDate(null))
        .thenReturn(TestReportFactory.createExpenseClaims());
    when(insightDao.getAllStaffCCInfoByIDs(anySet()))
        .thenReturn(TestReportFactory.createStaffCCInfo(4));

    when(insightDao.getDisbursementsForCompanyAndECsPostedOnDate(
            anyList(), anyObject()))
        .thenAnswer(
            (Answer<List<Disbursement>>)
                invocation -> {
                  if (invocation.getArgument(0).toString().equals(TEST_COMPANY_CODE)) {
                    return TestReportFactory.createDisbursements();
                  } else {
                    return new ArrayList() {
                      {
                        add(
                            Disbursement.Builder.aDisbursement()
                                .withCurrencyCode(testCompany2Code)
                                .withVendorCode("V5")
                                .withVendorName("user 5")
                                .withAmount(BigDecimal.valueOf(18))
                                .withDisbursementNo("D5")
                                .withEcRefNo("EC5")
                                .withVoucherNo("V5")
                                .build());
                      }
                    };
                  }
                });

    List<RemittanceReport> reportList = reportService.generateReportDataOnProcessDate(null);
    assertThat(reportList, hasSize(4));
    Map<String, List<RemittanceReport>> reportsByCompany =
        reportList.stream().collect(Collectors.groupingBy(RemittanceReport::getCompanyCode));
    assertThat(reportsByCompany.entrySet(), hasSize(2));
    assertThat(reportsByCompany, hasKey(TEST_COMPANY_CODE));
    assertThat(reportsByCompany.get(TEST_COMPANY_CODE), hasSize(3));

    RemittanceReport reportWithTwoECs =
        reportsByCompany.get(TEST_COMPANY_CODE).stream()
            .filter(x -> x.getDisbursementId().equals("D1"))
            .findFirst()
            .get();
    assertThat(reportWithTwoECs.getLineItems(), hasSize(2));
    assertThat(reportWithTwoECs.getLineItems(), everyItem(hasProperty("cardNo", notNullValue())));
    assertThat(
        reportWithTwoECs.getLineItems(), everyItem(hasProperty("cardHolderName", notNullValue())));

    RemittanceReport reportWithSingleEC =
        reportsByCompany.get(TEST_COMPANY_CODE).stream()
            .filter(x -> x.getDisbursementId().equals("D2"))
            .findFirst()
            .get();
    assertThat(reportWithSingleEC.getLineItems(), hasSize(1));
    // because there is no matching record with name user2 in cc info table
    assertThat(reportWithSingleEC.getLineItems(), everyItem(hasProperty("cardNo", nullValue())));
    assertThat(
        reportWithSingleEC.getLineItems(), everyItem(hasProperty("cardHolderName", nullValue())));

    assertThat(reportsByCompany, hasKey(testCompany2Code));
    assertThat(reportsByCompany.get(testCompany2Code), hasSize(1));
    RemittanceReport reportForCompany2 = reportsByCompany.get(testCompany2Code).get(0);
    assertThat(reportForCompany2.getDisbursementId(), equalTo("D5"));
    assertThat(reportForCompany2.getLineItems(), hasSize(1));
    assertThat(reportForCompany2.getLineItems(), everyItem(hasProperty("cardNo", notNullValue())));
    assertThat(
        reportForCompany2.getLineItems(), everyItem(hasProperty("cardHolderName", notNullValue())));

    assertThat(reportForCompany2.getLineItems().get(0).getEcRefNo(), equalTo("EC5"));
  }

  @Test
  void sendReport_no_recipient() throws IOException {

    reportService.sendReport(
        Collections.singletonList(
            new ClassPathResource("/PCCW1001429_20190117000000.csv").getFile()));

    ArgumentCaptor<EmailRequest> captor = ArgumentCaptor.forClass(EmailRequest.class);

    verify(emailService, times(0)).sendEmail(captor.capture());
  }

  @Test
  void sendReport() throws IOException {
    List<RecipientGroup> groups = new ArrayList<>();
    RecipientGroup group = new RecipientGroup("", "test@test.com");
    groups.add(group);

    when(insightDao.getRecipientGroupForJob(anyString())).thenReturn(groups);

    File testFile = new ClassPathResource("/PCCW1001429_20190117000000.csv").getFile();
    reportService.sendReport(Collections.singletonList(testFile));

    ArgumentCaptor<EmailRequest> captor = ArgumentCaptor.forClass(EmailRequest.class);

    verify(emailService, times(1)).sendEmail(captor.capture());
    assertThat(captor.getValue().getAttachments(), hasSize(1));
    assertThat(
        captor.getValue().getAttachments().get(0).getFileName(), equalTo(testFile.getName()));
    assertThat(
        captor.getValue().getRecipients().get(0).getEmailAddress(), equalTo(testRecipientAddress));
    assertThat(captor.getValue().getText(), containsString("Please find attached control report"));
  }
}
