package com.pccw.schedule.factory;

import static com.pccw.schedule.dto.report.Constants.ARM_CODE;
import static com.pccw.schedule.dto.report.Constants.BANK_NAME;

import com.pccw.schedule.dto.BAMLCardType;
import com.pccw.schedule.dto.Disbursement;
import com.pccw.schedule.dto.ExpenseClaimDetail;
import com.pccw.schedule.dto.StaffCreditCardInfo;
import com.pccw.schedule.dto.StaffInfo;
import com.pccw.schedule.dto.report.Constants;
import com.pccw.schedule.dto.report.RemittanceReport;
import com.pccw.schedule.dto.report.ReportLineItem;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.RandomStringUtils;

public class TestReportFactory {

  public static final String TEST_DISBURSEMENT_ID = "DISB0123456";
  public static final String TEST_COMPANY_CODE = "010";
  public static final String TEST_CURRENCY_CODE = "HKD";

  public static File[] getReportFiles(String reportFileLocation) {
    return Paths.get(reportFileLocation)
        .toFile()
        .listFiles(
            (dir, name) ->
                (name.endsWith(".txt") || name.endsWith(".csv"))
                    && name.contains(LocalDate.now().format(Constants.REPORT_FILENAME_DATEFORMAT))
                    && name.contains(ARM_CODE));
  }

  public static StaffInfo createStaffInfo(String staffNo) {
    StaffInfo staffInfo = new StaffInfo();
    staffInfo.setEmail(
        RandomStringUtils.randomAlphabetic(3)
            + "@"
            + RandomStringUtils.randomAlphabetic(3)
            + ".com");
    staffInfo.setStaffNo(staffNo);
    staffInfo.setLoginName(RandomStringUtils.randomAlphanumeric(6));

    return staffInfo;
  }

  public static RemittanceReport createRemittanceReport() {
    List<ReportLineItem> reportLineItems =
        new ArrayList() {
          {
            add(
                ReportLineItem.Builder.aReportLineItem()
                    .withCardNo("1111222233334444")
                    .withAmount(new BigDecimal("423.277"))
                    .build());
            add(
                ReportLineItem.Builder.aReportLineItem()
                    .withCardNo("1111222233334445")
                    .withAmount(new BigDecimal("42327"))
                    .build());
          }
        };
    return RemittanceReport.Builder.aReport()
        .withCurrencyCode(TEST_CURRENCY_CODE)
        .withCompanyCode("030")
        .withDisbursementId("D11111")
        .withLineItems(reportLineItems)
        .build();
  }

  public static RemittanceReport createControlReport() {
    List<ReportLineItem> reportLineItems =
        new ArrayList() {
          {
            add(
                ReportLineItem.Builder.aReportLineItem()
                    .withCardNo("1111222233334444")
                    .withAmount(new BigDecimal("12345678"))
                    .withEcRefNo("EC123456")
                    .withStaffName("a b")
                    .withCardHolderName("c d")
                    .build());
            add(
                ReportLineItem.Builder.aReportLineItem()
                    .withCardNo("1111222233334445")
                    .withAmount(new BigDecimal("40.5"))
                    .withEcRefNo("EC123457")
                    .withStaffName("e f")
                    .withCardHolderName("h i")
                    .build());
          }
        };

    LocalDate now = LocalDate.now();
    return RemittanceReport.Builder.aReport()
        .withLineItems(reportLineItems)
        .withCurrencyCode(TEST_CURRENCY_CODE)
        .withCompanyCode(TEST_COMPANY_CODE)
        .withDisbursementId(TEST_DISBURSEMENT_ID)
        .withPostDate(now)
        .withPaymentDate(now.minusDays(2))
        .withVendorCode("VN0009")
        .withVendorName("BAML - P - Card")
        .build();
  }

  public static List<ExpenseClaimDetail> createExpenseClaims() {
    return new ArrayList() {
      {
        add(
            new ExpenseClaimDetail(
                "EC1", TEST_COMPANY_CODE, "user1", "a b", "1", TEST_CURRENCY_CODE));
        add(
            new ExpenseClaimDetail(
                "EC2", TEST_COMPANY_CODE, "user1", "a b", "1", TEST_CURRENCY_CODE));
        add(
            new ExpenseClaimDetail(
                "EC3", TEST_COMPANY_CODE, "user2", "c d", "1", TEST_CURRENCY_CODE));
        add(
            new ExpenseClaimDetail(
                "EC4", TEST_COMPANY_CODE, "user3", "e f", "1", TEST_CURRENCY_CODE));

        add(
            new ExpenseClaimDetail(
                "EC5",
                "020",
                "user5",
                RandomStringUtils.randomAlphabetic(3) + " " + RandomStringUtils.randomAlphabetic(3),
                "1",
                TEST_CURRENCY_CODE));

        add(
            new ExpenseClaimDetail(
                "EC6",
                "020",
                "user6",
                RandomStringUtils.randomAlphabetic(3) + " " + RandomStringUtils.randomAlphabetic(3),
                null,
                TEST_CURRENCY_CODE));
      }
    };
  }

  public static List<StaffCreditCardInfo> createStaffCCInfo(int number) {
    return new ArrayList() {
      {
        for (int i = 0; i < number - 1; i++) {
          StaffCreditCardInfo staffCreditCardInfo = new StaffCreditCardInfo();
          staffCreditCardInfo.setStaffNo(RandomStringUtils.randomNumeric(6));
          staffCreditCardInfo.setLoginName("user1");
          staffCreditCardInfo.setCardNo(RandomStringUtils.randomNumeric(16));
          staffCreditCardInfo.setCardHolderFirstName(RandomStringUtils.randomAlphanumeric(4));
          staffCreditCardInfo.setCardHolderLastName(RandomStringUtils.randomAlphanumeric(4));
          staffCreditCardInfo.setCurrency(TEST_CURRENCY_CODE);
          staffCreditCardInfo.setCardType(BAMLCardType.TECard.name());
          staffCreditCardInfo.setCardStatus("A");
          staffCreditCardInfo.setBank(BANK_NAME);
          staffCreditCardInfo.setProgramCode(ARM_CODE);
          staffCreditCardInfo.setEffectiveDate(LocalDate.now().minusDays(10));
          staffCreditCardInfo.setId(1);

          add(staffCreditCardInfo);
        }

        StaffCreditCardInfo staffCreditCardInfo = new StaffCreditCardInfo();
        staffCreditCardInfo.setStaffNo(RandomStringUtils.randomNumeric(6));
        staffCreditCardInfo.setLoginName("user5");
        staffCreditCardInfo.setCardNo(RandomStringUtils.randomNumeric(16));
        staffCreditCardInfo.setCardHolderFirstName(RandomStringUtils.randomNumeric(4));
        staffCreditCardInfo.setCurrency(TEST_CURRENCY_CODE);
        staffCreditCardInfo.setCardType(BAMLCardType.PCard.name());
        staffCreditCardInfo.setCardStatus("A");
        staffCreditCardInfo.setBank(BANK_NAME);
        staffCreditCardInfo.setProgramCode(ARM_CODE);
        staffCreditCardInfo.setEffectiveDate(LocalDate.now().minusDays(10));
        staffCreditCardInfo.setId(1);

        add(staffCreditCardInfo);
      }
    };
  }

  public static List<Disbursement> createDisbursements() {
    LocalDate now = LocalDate.now();
    return new ArrayList() {
      {
        add(
            Disbursement.Builder.aDisbursement()
                .withCurrencyCode(TEST_CURRENCY_CODE)
                .withPaymentDate(now.minusDays(2))
                .withPostDate(now.minusDays(1))
                .withVendorCode("V1")
                .withVendorName("user 1")
                .withAmount(BigDecimal.ONE)
                .withDisbursementNo("D1")
                .withEcRefNo("EC1")
                .withVoucherNo("V1")
                .build());

        add(
            Disbursement.Builder.aDisbursement()
                .withCurrencyCode(TEST_CURRENCY_CODE)
                .withPaymentDate(now.minusDays(2))
                .withPostDate(now.minusDays(1))
                .withVendorCode("V1")
                .withVendorName("user 1")
                .withAmount(BigDecimal.TEN)
                .withDisbursementNo("D1")
                .withEcRefNo("EC2")
                .withVoucherNo("V2")
                .build());

        add(
            Disbursement.Builder.aDisbursement()
                .withCurrencyCode(TEST_CURRENCY_CODE)
                .withPaymentDate(now.minusDays(20))
                .withPostDate(now.minusDays(10))
                .withVendorCode("V3")
                .withVendorName("user 2")
                .withAmount(BigDecimal.valueOf(11))
                .withDisbursementNo("D2")
                .withEcRefNo("EC3")
                .withVoucherNo("V3")
                .build());

        add(
            Disbursement.Builder.aDisbursement()
                .withCurrencyCode(TEST_CURRENCY_CODE)
                .withPaymentDate(now.minusDays(21))
                .withPostDate(now.minusDays(11))
                .withVendorCode("V4")
                .withVendorName("user 3")
                .withAmount(BigDecimal.valueOf(12))
                .withDisbursementNo("D3")
                .withEcRefNo("EC4")
                .withVoucherNo("V4")
                .build());
      }
    };
  }
}
