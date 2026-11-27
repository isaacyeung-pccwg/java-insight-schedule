package com.pccw.schedule.service.impl;

import com.pccw.common.dto.email.Attachment;
import com.pccw.common.dto.email.EmailRequest;
import com.pccw.common.dto.email.Recipient;
import com.pccw.common.dto.email.RecipientGroup;
import com.pccw.common.service.EmailService;
import com.pccw.common.service.cryptography.EncryptionService;
import com.pccw.common.service.cryptography.impl.EncryptionServiceImpl;
import com.pccw.schedule.dao.InsightDao;
import com.pccw.schedule.dto.Disbursement;
import com.pccw.schedule.dto.ExpenseClaimDetail;
import com.pccw.schedule.dto.StaffCreditCardInfo;
import com.pccw.schedule.dto.report.RemittanceReport;
import com.pccw.schedule.dto.report.ReportLineItem;
import com.pccw.schedule.service.ReportService;
import com.pccw.schedule.util.MaskUtil;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.QuoteMode;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.mail.Message;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.pccw.schedule.dto.report.Constants.*;

@Service
public class ReportServiceImpl implements ReportService {

  private Logger log = LoggerFactory.getLogger(getClass());

  @Value("${report.files.location}")
  private String reportFileLocation;

  @Value("${report.files.encrypt.key}")
  private String encryptKey;

  @Value("${mail.from}")
  private String from;

  private final EmailService emailService;
  private final InsightDao insightDao;
  private final EncryptionService encryptionService = new EncryptionServiceImpl();

  /**
   * Implementation for ReportService.
   *
   * @param insightDao InsightDao
   * @param emailService EmailService
   */
  @Autowired
  public ReportServiceImpl(InsightDao insightDao, EmailService emailService) {
    this.insightDao = insightDao;
    this.emailService = emailService;
  }

  @Override
  public File buildRemittanceReport(RemittanceReport remittanceReport) {
    if (remittanceReport == null
        || remittanceReport.getLineItems() == null
        || remittanceReport.getLineItems().isEmpty()
        || remittanceReport.getCurrencyCode() == null) {
      throw new IllegalArgumentException("Bad report data " + remittanceReport);
    }

    Path path =
        Paths.get(
            reportFileLocation
                + File.separator
                + buildControlReportFileNamePrefix(remittanceReport)
                + LocalDate.now().format(REPORT_FILENAME_DATEFORMAT)
                + ".txt");

    BigDecimal totalAmount =
        remittanceReport.getLineItems().stream()
            .map(ReportLineItem::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    try (BufferedWriter writer = Files.newBufferedWriter(path)) {
      if (writer != null) {
        writer.write(
            "00"
                + LocalDate.now().format(REPORT_FILENAME_DATEFORMAT)
                + CUSTOMER_CODE
                + remittanceReport.getCurrencyCode());
        writer.newLine();
        for (ReportLineItem lineItem : remittanceReport.getLineItems()) {
          writer.write(
              "10-00"
                  + leftPaddingWithZero(
                      lineItem.getAmount().multiply(BigDecimal.valueOf(100)).longValue(), 9)
                  + lineItem.getCardNo());
          writer.newLine();
        }

        writer.write(
            "99"
                + leftPaddingWithZero(totalAmount.multiply(BigDecimal.valueOf(100)).longValue(), 19)
                + leftPaddingWithZero(remittanceReport.getLineItems().size(), 6));
        writer.flush();

        log.info("Remittance report successfully generated at {}", path);
      }
    } catch (IOException e) {
      log.error("Error occurred while building remittance report: " + e.getMessage(), e);
    }

    try {
      return encryptionService.encryptFile(path.toFile(), encryptKey);
    } finally {
      if (FileUtils.deleteQuietly(path.toFile())) {
        log.info("Original report {} was deleted successfully...", path);
      }
    }
  }

  private String leftPaddingWithZero(Object obj, int totalLength) {
    String originalString = obj.toString();
    StringBuilder sb = new StringBuilder();
    int count = 0;
    while (count < totalLength) {
      sb.append("0");
      count++;
    }
    return sb.toString().substring(originalString.length()) + originalString;
  }

  @Override
  public File buildControlReport(RemittanceReport controlReport) {
    if (controlReport == null
        || controlReport.getLineItems() == null
        || controlReport.getLineItems().isEmpty()
        || controlReport.getCurrencyCode() == null && controlReport.getCompanyCode() == null
        || controlReport.getDisbursementId() == null) {
      throw new IllegalArgumentException("Bad report data " + controlReport);
    }

    LocalDate now = LocalDate.now();
    String reportFileNamePrefix = buildControlReportFileNamePrefix(controlReport);

    Path path =
        Paths.get(
            reportFileLocation
                + File.separator
                + reportFileNamePrefix
                + "ControlRpt_"
                + now.format(REPORT_FILENAME_DATEFORMAT)
                + ".csv");

    BigDecimal totalAmount =
        controlReport.getLineItems().stream()
            .map(ReportLineItem::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

    try (BufferedWriter writer = Files.newBufferedWriter(path);
        CSVPrinter csvPrinter =
            new CSVPrinter(writer, CSVFormat.DEFAULT.withQuoteMode(QuoteMode.NON_NUMERIC))) {

      csvPrinter.printRecord("RemittanceReport Date: ", now.format(REPORT_CONTENT_DATEFORMAT));
      csvPrinter.printRecord(
          "BAML Remittance File: ",
          reportFileNamePrefix + now.format(REPORT_FILENAME_DATEFORMAT) + ".csv");
      csvPrinter.printRecord("Vendor Code: ", controlReport.getVendorCode());
      csvPrinter.printRecord("Vendor Name: ", controlReport.getVendorName());
      csvPrinter.printRecord("Disbursement No: ", controlReport.getDisbursementId());
      csvPrinter.printRecord(
          "Payment Date: ", controlReport.getPaymentDate().format(REPORT_CONTENT_DATEFORMAT));
      csvPrinter.printRecord(
          "Post Date: ", controlReport.getPostDate().format(REPORT_CONTENT_DATEFORMAT));
      csvPrinter.printRecord(
          "Total Payment: ",
          controlReport.getCurrencyCode() + "  " + REPORT_DECIMAL_FORMAT.format(totalAmount));

      csvPrinter.println();
      csvPrinter.println();

      csvPrinter.printRecord(
          "Company Code",
          "EC ID",
          "Requester",
          "Card Holder Name",
          "Card No",
          "EC Payment Currency",
          "EC Payment Amount");

      for (ReportLineItem lineItem : controlReport.getLineItems()) {
        csvPrinter.printRecord(
            "'" + controlReport.getCompanyCode(),
            lineItem.getEcRefNo(),
            lineItem.getStaffName(),
            lineItem.getCardHolderName(),
            MaskUtil.mask(lineItem.getCardNo(), 5, "#", true),
            controlReport.getCurrencyCode(),
            REPORT_DECIMAL_FORMAT.format(lineItem.getAmount()));
      }

      csvPrinter.printRecord(
          "",
          "",
          "",
          "",
          "Total EC Amount",
          controlReport.getCurrencyCode(),
          REPORT_DECIMAL_FORMAT.format(totalAmount));
      csvPrinter.printRecord(
          "", "", "", "", "Total No. of Records", controlReport.getLineItems().size());

      csvPrinter.flush();
      log.info("Control report successfully generated at {}", path);
    } catch (IOException e) {
      log.error("Error occurred while building control report: " + e.getMessage(), e);
    }

    return path.toFile();
  }

  @Override
  public List<RemittanceReport> generateReportDataOnProcessDate(LocalDate date) {
    List<ExpenseClaimDetail> expenseClaims =
        insightDao.getECsUsingTEOrPurchaseCardOnProcessDate(date);
    Set<Integer> ccInfoIDs =
        expenseClaims.stream()
            .filter(x -> x.getCcInfoId() != null)
            .map(x -> Integer.valueOf(x.getCcInfoId()))
            .collect(Collectors.toSet());

    if (log.isDebugEnabled()) {
      log.debug(
          "Retrieving CC INFO for IDs {} for ECs {}",
          ccInfoIDs,
          expenseClaims.stream().map(ExpenseClaimDetail::getEcRefNo).collect(Collectors.toSet()));
    }

    List<StaffCreditCardInfo> ccInfoList = insightDao.getAllStaffCCInfoByIDs(ccInfoIDs);

    Map<String, List<ExpenseClaimDetail>> companyExpenseClaimsMap =
        expenseClaims.stream().collect(Collectors.groupingBy(ExpenseClaimDetail::getCompanyCode));

    return companyExpenseClaimsMap.entrySet().stream()
        .flatMap(
            entry -> {
              String companyCode = entry.getKey();
              List<ExpenseClaimDetail> ecByCompany = entry.getValue();

              List<Disbursement> disbursementsByCompany = insightDao.getDisbursementsForCompanyAndECsPostedOnDate(ecByCompany, date);
              Map<String, List<Disbursement>> disbursementsByDisbursementNo =
                  disbursementsByCompany.stream()
                      .collect(Collectors.groupingBy(Disbursement::getDisbursementNo));
              return disbursementsByDisbursementNo.entrySet().stream()
                  .map(
                      disbursementByDisbursementNo -> {
                        List<Disbursement> disbursements = disbursementByDisbursementNo.getValue();

                        return RemittanceReport.Builder.aReport()
                            .withDisbursementId(disbursements.get(0).getDisbursementNo())
                            .withCurrencyCode(disbursements.get(0).getCurrencyCode())
                            .withCompanyCode(companyCode)
                            .withPaymentDate(disbursements.get(0).getPaymentDate())
                            .withPostDate(disbursements.get(0).getPostDate())
                            .withVendorCode(disbursements.get(0).getVendorCode())
                            .withVendorName(disbursements.get(0).getVendorName())
                            .withLineItems(
                                buildReportLineItems(expenseClaims, ccInfoList, disbursements))
                            .build();
                      });
            })
        .collect(Collectors.toList());
  }

  private List<ReportLineItem> buildReportLineItems(
      List<ExpenseClaimDetail> expenseClaims,
      List<StaffCreditCardInfo> ccInfoList,
      List<Disbursement> disbursements) {
    return disbursements.stream()
        .map(
            disbursement -> {
              Optional<ExpenseClaimDetail> ec =
                  expenseClaims.stream()
                      .filter(x -> x.getEcRefNo().equals(disbursement.getEcRefNo()))
                      .findFirst();
              String requester = ec.map(ExpenseClaimDetail::getRequester).orElse(null);
              String id = ec.map(ExpenseClaimDetail::getCcInfoId).orElse("-1");

              Optional<StaffCreditCardInfo> ccInfo =
                  ccInfoList.stream()
                      .filter(
                          x ->
                              x.getLoginName().equals(requester)
                                  && x.getId() == Integer.parseInt(id))
                      .findFirst();

              return ReportLineItem.Builder.aReportLineItem()
                  .withCardHolderName(
                      ccInfo
                          .map(
                              x ->
                                  StringUtils.joinWith(
                                      " ", x.getCardHolderFirstName(), x.getCardHolderLastName()))
                          .orElse(null))
                  .withRequester(requester)
                  .withStaffName(ec.map(ExpenseClaimDetail::getStaffName).orElse(null))
                  .withEcRefNo(disbursement.getEcRefNo())
                  .withAmount(disbursement.getAmount())
                  .withCardNo(ccInfo.map(StaffCreditCardInfo::getCardNo).orElse(null))
                  .build();
            })
        .collect(Collectors.toList());
  }

  private String buildControlReportFileNamePrefix(RemittanceReport remittanceReport) {
    return REPORT_FILE_NAME_PREFIX
        + remittanceReport.getCurrencyCode()
        + "_"
        + ARM_CODE
        + "_GBU_"
        + (remittanceReport.getCompanyCode() != null ? remittanceReport.getCompanyCode() : "")
        + (remittanceReport.getDisbursementId() != null ? remittanceReport.getDisbursementId() : "")
        + "_";
  }

  @Override
  public void sendReport(List<File> reports) {

    List<RecipientGroup> recipientGroup =
        insightDao.getRecipientGroupForJob(INSIGHT_SCHEDULE_JOB_NAME);

    log.debug("Sending control report to recipients {}", recipientGroup);

    if (recipientGroup != null && !recipientGroup.isEmpty()) {
      Set<String> recipients =
              recipientGroup.stream()
                      .map(recipient -> recipient.getEmailAddress())
                      .collect(Collectors.toSet());

      if (!reports.isEmpty()) {
        emailService.sendEmail(
            EmailRequest.EmailRequestBuilder.anEmailRequest()
                .withSubject(BAML_CONTROL_REPORT_EMAIL_SUBJECT)
                .withFrom(from)
                .withRecipients(
                    recipients.stream()
                        .map(email -> new Recipient(Message.RecipientType.TO, email))
                        .collect(Collectors.toList()))
                .withText("Please find attached control report \n")
                .withAttachments(
                    reports.stream()
                        .map(report -> new Attachment(report.getName(), report))
                        .collect(Collectors.toList()))
                .build());
      } else {
        emailService.sendEmail(
            EmailRequest.EmailRequestBuilder.anEmailRequest()
                .withSubject(BAML_CONTROL_REPORT_EMAIL_SUBJECT)
                .withFrom(from)
                .withRecipients(
                    recipientGroup.stream()
                        .map(
                            recipient ->
                                new Recipient(
                                    Message.RecipientType.TO, recipient.getEmailAddress()))
                        .collect(Collectors.toList()))
                .withText("No report's been generated today \n")
                .build());
      }

      log.debug("Reports emailed successfully...");
    }
  }
}
