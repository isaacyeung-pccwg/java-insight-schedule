package com.pccw.schedule.dto.report;

import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;

public class Constants {

  public static final String BAML_CONTROL_REPORT_EMAIL_SUBJECT = "BAML - Control File";
  public static final String IMPORT_CC_CARDHOLDER_INFO_REPORT_EMAIL_SUBJECT =
      "BAML Cardholder Import - Summary Report";
  public static final String IMPORT_CC_ERROR_REPORT_EMAIL_SUBJECT =
      "BAML Cardholder Import - Error";
  public static final String INSIGHT_SCHEDULE_JOB_NAME = "REMITTANCE AND CONTROL REPORT";
  public static final String ARM_CODE = "ARM8CX";
  public static final String PROGRAM_CODE_TECARD = "1001429";
  public static final String PROGRAM_CODE_PCARD = "1001427";
  public static final String CUSTOMER_CODE = "8CX";
  public static final DateTimeFormatter REPORT_CONTENT_DATEFORMAT =
      DateTimeFormatter.ofPattern("dd-MMM-yyyy");
  public static final DateTimeFormatter BAML_CARDHOLDER_INFO_CSV_DATEFORMAT =
      DateTimeFormatter.ofPattern("MM/dd/yyyy");
  public static final DateTimeFormatter REPORT_FILENAME_DATEFORMAT =
      DateTimeFormatter.ofPattern("yyyyMMdd");
  public static final DecimalFormat REPORT_DECIMAL_FORMAT = new DecimalFormat("#,##0.00");
  public static final String REPORT_FILE_NAME_PREFIX = "APAC_";
  public static final String GENERIC_CODE_CATEGORY = "ECCardCurr";

  public static final String BANK_NAME = "BAML";
  public static final String PURCHASE_CARD_TYPE_FILE_NAME = "pccw1001427";
  public static final String TE_CARD_TYPE_FILE_NAME = "pccw1001429";

  public static final String JOB_COMPLETED_MESSAGE = "Job completed..";

  public static final String LAST_MODIFIED_DATE = "-lastModifiedDate";

  public static final String TARGET_REPORT_DATE_KEY = "targetDate";
}
