package com.pccw.schedule.service.impl;

import static com.pccw.schedule.dto.report.Constants.BAML_CARDHOLDER_INFO_CSV_DATEFORMAT;
import static com.pccw.schedule.dto.report.Constants.BANK_NAME;
import static com.pccw.schedule.dto.report.Constants.IMPORT_CC_CARDHOLDER_INFO_REPORT_EMAIL_SUBJECT;
import static com.pccw.schedule.dto.report.Constants.IMPORT_CC_ERROR_REPORT_EMAIL_SUBJECT;
import static com.pccw.schedule.dto.report.Constants.PROGRAM_CODE_PCARD;
import static com.pccw.schedule.dto.report.Constants.PROGRAM_CODE_TECARD;

import com.pccw.common.dto.email.EmailRequest;
import com.pccw.common.dto.email.Recipient;
import com.pccw.common.dto.email.RecipientGroup;
import com.pccw.common.dto.email.RecipientGroupType;
import com.pccw.common.exception.BadFileException;
import com.pccw.common.model.AbstractResult;
import com.pccw.common.model.ErrorResult;
import com.pccw.common.model.ExpiredErrorResult;
import com.pccw.common.model.SuccesfulResult;
import com.pccw.common.service.EmailService;
import com.pccw.schedule.dao.InsightDao;
import com.pccw.schedule.dto.BAMLCardType;
import com.pccw.schedule.dto.ImportLog;
import com.pccw.schedule.dto.StaffCreditCardInfo;
import com.pccw.schedule.dto.StaffInfo;
import com.pccw.schedule.dto.report.ImportCCInfoJobReport;
import com.pccw.schedule.service.ImportCCInfoService;
import com.pccw.schedule.util.ImportCCJobUtil;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.mail.Message;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.commons.validator.routines.CreditCardValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring5.SpringTemplateEngine;

@Service
public class ImportCCInfoServiceImpl implements ImportCCInfoService {

  private Logger log = LoggerFactory.getLogger(getClass());

  private static final String NO_MATCH_STAFF_FOUND_MSG = "No match staff found";
  private static final String CREDIT_CARD_IN_DIFFERNT_STAFF_MSG =
      "Duplicate card in different staff";
  private static final String STAFF_QUIT_WHILE_CREDIT_CARD_IS_STILL_ACTIVE_MSG =
      "Staff left the company but Credit Card status is still ‘Active’";
  private final InsightDao insightDao;
  private final EmailService emailService;
  private final SpringTemplateEngine templateEngine;

  @Value("${mail.from}")
  private String from;

  @Value("${import.cc.job.name}")
  private String importCCJobName;

  @Value("${baml.import.log.report.recent.days:7}")
  private int recentLogsOfDays;

  /**
   * Implementation to import CC info.
   *
   * @param insightDao InsightDao
   * @param emailService EmailService
   * @param templateEngine SpringTemplateEngine
   */
  @Autowired
  public ImportCCInfoServiceImpl(
      InsightDao insightDao, EmailService emailService, SpringTemplateEngine templateEngine) {
    this.insightDao = insightDao;
    this.emailService = emailService;
    this.templateEngine = templateEngine;
  }

  @Override
  public Path findLatestCSVFile(String csvFileLocation, String csvFileSuffix) {
    try (Stream<Path> csvStream = Files.list(Paths.get(csvFileLocation))) {
      Optional<Path> filePath =
          csvStream
              .filter(x -> x.toString().toLowerCase().contains(csvFileSuffix))
              .max(Comparator.comparing(ImportCCJobUtil::getFileModifiedDateTime));

      if (!filePath.isPresent()) {
        throw new BadFileException("No CSV found for " + csvFileSuffix + " at " + csvFileLocation);
      }

      return filePath.get();
    } catch (IOException e) {
      throw new BadFileException("Error reading file from " + csvFileLocation);
    }
  }

  @Override
  public void deleteOldCSVFile(String csvFileLocation, String csvFileSuffix) {

    try (Stream<Path> csvStream = Files.list(Paths.get(csvFileLocation))) {
      List<Path> oldCsvFiles = new ArrayList<>();

      oldCsvFiles =
          csvStream
              .filter(x -> x.toString().toLowerCase().contains(csvFileSuffix))
              .collect(Collectors.toList());

      oldCsvFiles.forEach(
          x -> {
            try {
              Files.deleteIfExists(x);
            } catch (IOException ex) {

            }
          });

    } catch (IOException e) {
      throw new BadFileException("Error reading file from " + csvFileLocation);
    }
  }

  private StaffCreditCardInfo initStaffCCInfo(Path csvFilePath, CSVRecord csvRecord) {
    StaffCreditCardInfo staffCreditCardInfo = new StaffCreditCardInfo();
    staffCreditCardInfo.setCompanyCode(csvRecord.get(0));
    staffCreditCardInfo.setStaffNo(csvRecord.get(1).trim());
    staffCreditCardInfo.setCardHolderFirstName(csvRecord.get(2));
    staffCreditCardInfo.setCardHolderLastName(csvRecord.get(3));
    staffCreditCardInfo.setCardNo(csvRecord.get(4));
    staffCreditCardInfo.setCardStatus(csvRecord.get(5));
    staffCreditCardInfo.setCsvDateString(csvRecord.get(6));
    staffCreditCardInfo.setCardStatusDescription(
        insightDao.getGenericCodeDescriptionByCodeTypeCodeCatAndCodeValue(
            "ECBAMLCard", "Status", staffCreditCardInfo.getCardStatus()));

    staffCreditCardInfo.setBank(BANK_NAME);
    //        staffCreditCardInfo.setProgramCode(ARM_CODE);

    switch (ImportCCJobUtil.getCardTypeByFileName(csvFilePath.toFile().getName())) {
      case PCard:
        staffCreditCardInfo.setProgramCode(PROGRAM_CODE_PCARD);
        break;
      case TECard:
        staffCreditCardInfo.setProgramCode(PROGRAM_CODE_TECARD);
        break;
      default:
        break;
    }
    staffCreditCardInfo.setCsvRowNumber(csvRecord.getRecordNumber() - 1);

    staffCreditCardInfo.setCardType(
        ImportCCJobUtil.getCardTypeByFileName(csvFilePath.toFile().getName()).name());

    return staffCreditCardInfo;
  }

  private AbstractResult<StaffCreditCardInfo> validateAndBuildResult(
      StaffCreditCardInfo staffCreditCardInfo) {
    ErrorResult<StaffCreditCardInfo> errorResult = new ErrorResult<>(staffCreditCardInfo);

    if (!new CreditCardValidator().isValid(staffCreditCardInfo.getCardNo())) {
      errorResult.addMessage("Invalid CC number: " + staffCreditCardInfo.getMaskedCardNo());
    }

    if (StringUtils.isBlank(staffCreditCardInfo.getCardHolderFirstName())) {
      errorResult.addMessage("Card holder first name is blank");
    }

    try {
      LocalDate effectiveDate;
      effectiveDate =
          LocalDate.parse(
              staffCreditCardInfo.getCsvDateString(), BAML_CARDHOLDER_INFO_CSV_DATEFORMAT);
      staffCreditCardInfo.setEffectiveDate(effectiveDate);
    } catch (DateTimeParseException e) {
      errorResult.addMessage("Invalid Date,Should be MM/dd/yyyy");
    }
    if (errorResult.getMessages().isEmpty()) {
      return new SuccesfulResult<>(staffCreditCardInfo);
    } else {
      return errorResult;
    }
  }

  @Override
  @Transactional
  public ImportCCInfoJobReport saveOrUpdateCCInfo(
      List<AbstractResult<StaffCreditCardInfo>> results, Path csvFilePath) {

    if (results.isEmpty()) {
      return null;
    }

    List<StaffCreditCardInfo> staffCreditCardInfoList =
        ImportCCJobUtil.getStaffCreditCardInfo(results);

    List<StaffCreditCardInfo> allStaffCreditCardInfo = insightDao.getAllStaffCCInfo();

    List<StaffCreditCardInfo> ccInfoToSave =
        staffCreditCardInfoList.stream()
            .filter(
                creditCardInfo ->
                    allStaffCreditCardInfo.stream()
                        .noneMatch(
                            x ->
                                x.getCardNo().equals(creditCardInfo.getCardNo())
                                    && StringUtils.isNotBlank(x.getStaffNo())
                                    && x.getStaffNo().equals(creditCardInfo.getStaffNo())))
            .peek(x -> x.setCreatedDate(LocalDate.now()))
            .collect(Collectors.toList());

    List<StaffCreditCardInfo> ccInfoToUpdate =
        staffCreditCardInfoList.stream()
            .filter(
                creditCardInfo ->
                    allStaffCreditCardInfo.stream()
                        .anyMatch(
                            x ->
                                x.getCardNo().equals(creditCardInfo.getCardNo())
                                    && x.getStaffNo().equals(creditCardInfo.getStaffNo())
                                    && !(x.getCardStatus().equals(creditCardInfo.getCardStatus())
                                        && x.getEffectiveDate()
                                                .compareTo(creditCardInfo.getEffectiveDate())
                                            == 0
                                        && x.getCardHolderFirstName()
                                            .equals(creditCardInfo.getCardHolderFirstName())
                                        && x.getCardHolderLastName()
                                            .equals(creditCardInfo.getCardHolderLastName()))))
            .collect(Collectors.toList());

    if (!ccInfoToSave.isEmpty()) {
      insightDao.batchInsertStaffCCInfo(ccInfoToSave);
      log.info("{} cc info inserted", ccInfoToSave.size());
    }
    if (!ccInfoToUpdate.isEmpty()) {
      insightDao.batchUpdateStaffCCInfo(ccInfoToUpdate);
      log.info("{} cc info updated", ccInfoToUpdate.size());
    }

    List<ErrorResult<StaffCreditCardInfo>> errorResults = ImportCCJobUtil.getErrorResult(results);
    List<ExpiredErrorResult<StaffCreditCardInfo>> expiredErrorResults = ImportCCJobUtil.getExpiredErrorResult(results);

    return ImportCCInfoJobReport.ImportCCInfoJobReportBuilder.anImportCCInfoJobReport()
        .withFileName(
            csvFilePath.toFile() != null ? csvFilePath.toFile().getName() : csvFilePath.toString())
        .withFileCreationDate(ImportCCJobUtil.getFileModifiedDateTime(csvFilePath).toLocalDate())
        .withImportDate(LocalDate.now())
        .withNoOfSaved(ccInfoToSave.size())
        .withNoOfUpdated(ccInfoToUpdate.size())
        .withNoOfUnMatched(
            (int)
                errorResults.stream()
                    .filter(x -> x.getMessages().contains(NO_MATCH_STAFF_FOUND_MSG))
                    .count())
        .withTotal(results.size())
        .withErrorResultList(errorResults)
        .withExpiredErrorResultList(expiredErrorResults)
        .build();
  }

  @Override
  public void sendReport(ImportCCInfoJobReport report, BAMLCardType cardType) {
    if (report == null || report.getTotal() == null || report.getTotal() == 0) {
      return;
    }

    List<RecipientGroup> recipientGroup =
        insightDao.getRecipientGroupForJob(importCCJobName + " " + cardType);

    if (report.getErrorResultList() == null || report.getErrorResultList().isEmpty()) {
      Set<String> recipients =
          recipientGroup.stream()
              .filter(recipient -> recipient.getEmailType() == RecipientGroupType.SUCCESS)
              .map(recipient -> recipient.getEmailAddress())
              .collect(Collectors.toSet());
      sendReportToRecipientWhenSuccess(report, cardType, recipients);
    } else {
      Set<String> recipients =
          recipientGroup.stream()
              .filter(recipient -> recipient.getEmailType() == RecipientGroupType.ERROR)
              .map(recipient -> recipient.getEmailAddress())
              .collect(Collectors.toSet());
      sendReportToRecipientWhenError(report, cardType, recipients);
    }
  }

  private void sendReportToRecipientWhenSuccess(
      ImportCCInfoJobReport report, BAMLCardType cardType, Set<String> recipients) {

    Context context = new Context();
    context.setVariable("report", report);
    context.setVariable("logs", insightDao.getAllImportLogsCreatedRecentDays(recentLogsOfDays));
    context.setVariable("days", recentLogsOfDays);
    String content = templateEngine.process("importCCInfoJobExceptionReport", context);

    emailService.sendEmail(
        EmailRequest.EmailRequestBuilder.anEmailRequest()
            .withText(content)
            .withSubject(IMPORT_CC_CARDHOLDER_INFO_REPORT_EMAIL_SUBJECT + " (" + cardType + ")")
            .withFrom(from)
            .withRecipients(
                recipients.stream()
                    .map(email -> new Recipient(Message.RecipientType.TO, email))
                    .collect(Collectors.toList()))
            .build());
  }

  private void sendReportToRecipientWhenError(
      ImportCCInfoJobReport report, BAMLCardType cardType, Set<String> recipients) {

    Context context = new Context();
    context.setVariable("report", report);
    context.setVariable("logs", insightDao.getAllImportLogsCreatedRecentDays(recentLogsOfDays));
    context.setVariable("days", recentLogsOfDays);
    String content = templateEngine.process("importCCInfoJobExceptionReport", context);

    emailService.sendEmail(
        EmailRequest.EmailRequestBuilder.anEmailRequest()
            .withText(content)
            .withSubject(IMPORT_CC_CARDHOLDER_INFO_REPORT_EMAIL_SUBJECT + " (" + cardType + ")")
            .withFrom(from)
            .withRecipients(
                recipients.stream()
                    .map(email -> new Recipient(Message.RecipientType.TO, email))
                    .collect(Collectors.toList()))
            .build());
  }

  @Override
  public void sendAlertEmail(BAMLCardType cardType, String text) {

    List<RecipientGroup> recipientGroup =
        insightDao.getRecipientGroupForJob(importCCJobName + " " + cardType);

    emailService.sendEmail(
        EmailRequest.EmailRequestBuilder.anEmailRequest()
            .withText(text)
            .withSubject(IMPORT_CC_ERROR_REPORT_EMAIL_SUBJECT)
            .withFrom(from)
            .withRecipients(
                recipientGroup.stream()
                    .filter(recipient -> recipient.getEmailType() == RecipientGroupType.FAILED)
                    .map(
                        recipient ->
                            new Recipient(Message.RecipientType.TO, recipient.getEmailAddress()))
                    .collect(Collectors.toList()))
            .build());
  }

  @Override
  public List<AbstractResult<StaffCreditCardInfo>> readCCInfoFromCSV(Path csvFilePath) {

    try (Reader reader = Files.newBufferedReader(csvFilePath);
        CSVParser csvParser = new CSVParser(reader, CSVFormat.DEFAULT.withIgnoreEmptyLines())) {

      List<CSVRecord> records = csvParser.getRecords();
      if (records.size() <= 1) {
        throw new BadFileException("No records in the csv");
      }

      List<AbstractResult<StaffCreditCardInfo>> result = new ArrayList<>();
      records.remove(0);

      for (CSVRecord csvRecord : records) {
        StaffCreditCardInfo staffCreditCardInfo = initStaffCCInfo(csvFilePath, csvRecord);

        result.add(handleStaffInfo(staffCreditCardInfo));
      }

      return result;

    } catch (IOException e) {
      throw new BadFileException(e.getMessage(), e);
    }
  }

  private AbstractResult<StaffCreditCardInfo> handleStaffInfo(
      StaffCreditCardInfo staffCreditCardInfo) {

    List<StaffInfo> staffInfoList =
        insightDao.getStaffInfoByStaffNo(staffCreditCardInfo.getStaffNo());

    if (!staffInfoList.isEmpty()) {
      StaffInfo staffInfo = staffInfoList.get(0);
      StaffCreditCardInfo ccInfo = new StaffCreditCardInfo();
      BeanUtils.copyProperties(staffCreditCardInfo, ccInfo);
      ccInfo.setLoginName(staffInfo.getLoginName());

      // check if there are any staff numbers except this one
      // have been associated with the same credit card number
      List<String> staffNoList =
          insightDao.getAllStaffNosByCreditCardNoExceptGivenStaffNo(
              staffCreditCardInfo.getCardNo(), staffCreditCardInfo.getStaffNo());
      if (staffNoList.isEmpty()) {
        // we got one unique staff for this credit card number
        if (staffInfo.getDateQuit() != null && ccInfo.getCardStatus().equalsIgnoreCase("A")) {
          ImportLog example = new ImportLog();
          example.setImportAccountNumber(ccInfo.getMaskedCardNo());
          example.setImportAccountStatus("A");
          example.setImportProgramCode(ccInfo.getProgramCode());
          example.setImportAccountType(ccInfo.getCardType());
          example.setImportStaffNo(staffInfo.getStaffNo());
          example.setImportRowNumber(ccInfo.getCsvRowNumber());
          example.setImportFailedReason(STAFF_QUIT_WHILE_CREDIT_CARD_IS_STILL_ACTIVE_MSG);
          if (ccInfo.getEffectiveDate() != null) {
            example.setImportAccountEffectiveDate(
                Timestamp.valueOf(ccInfo.getEffectiveDate().atStartOfDay()));
          }
          List<ImportLog> existingLogs = insightDao.findQuitStaffAndCreditCardLog(example);
          if (existingLogs != null && existingLogs.size() > 0) {
            if (existingLogs
                .get(0)
                .getCreatedAt()
                .after(DateUtils.addDays(new Date(), -recentLogsOfDays))) {
              return new ErrorResult<StaffCreditCardInfo>(
                  staffCreditCardInfo,
                  Collections.singletonList(STAFF_QUIT_WHILE_CREDIT_CARD_IS_STILL_ACTIVE_MSG));
            } else {
              return new ExpiredErrorResult<>(
                  staffCreditCardInfo,
                  Collections.singletonList(STAFF_QUIT_WHILE_CREDIT_CARD_IS_STILL_ACTIVE_MSG));
            }
          } else {
            insightDao.insertImportLog(example);
            return new ErrorResult<StaffCreditCardInfo>(
                staffCreditCardInfo,
                Collections.singletonList(STAFF_QUIT_WHILE_CREDIT_CARD_IS_STILL_ACTIVE_MSG));
          }
        }
        return validateAndBuildResult(ccInfo);
      } else {
        return new ErrorResult<StaffCreditCardInfo>(
            staffCreditCardInfo, Collections.singletonList(CREDIT_CARD_IN_DIFFERNT_STAFF_MSG));
      }
    } else {
      StaffCreditCardInfo ccInfo = new StaffCreditCardInfo();
      BeanUtils.copyProperties(staffCreditCardInfo, ccInfo);

      ImportLog example = new ImportLog();
      example.setImportAccountNumber(ccInfo.getMaskedCardNo());
      example.setImportAccountStatus("A");
      example.setImportProgramCode(ccInfo.getProgramCode());
      example.setImportAccountType(ccInfo.getCardType());
      example.setImportStaffNo(staffCreditCardInfo.getStaffNo());
      example.setImportRowNumber(ccInfo.getCsvRowNumber());
      example.setImportFailedReason(NO_MATCH_STAFF_FOUND_MSG);
      if (ccInfo.getEffectiveDate() != null) {
        example.setImportAccountEffectiveDate(
            Timestamp.valueOf(ccInfo.getEffectiveDate().atStartOfDay()));
      }
      List<ImportLog> existingLogs = insightDao.findQuitStaffAndCreditCardLog(example);
      if (existingLogs != null && existingLogs.size() > 0) {
        if (existingLogs
            .get(0)
            .getCreatedAt()
            .after(DateUtils.addDays(new Date(), -recentLogsOfDays))) {
          return new ErrorResult<StaffCreditCardInfo>(
              staffCreditCardInfo,
              Collections.singletonList(NO_MATCH_STAFF_FOUND_MSG));
        } else {
          return new ExpiredErrorResult<>(
              staffCreditCardInfo,
              Collections.singletonList(NO_MATCH_STAFF_FOUND_MSG));
        }
      } else {
        insightDao.insertImportLog(example);
        return new ErrorResult<StaffCreditCardInfo>(
            staffCreditCardInfo,
            Collections.singletonList(NO_MATCH_STAFF_FOUND_MSG));
      }
    }
  }
}
