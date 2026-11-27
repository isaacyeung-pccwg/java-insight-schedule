package com.pccw.schedule.dao.impl;

import static com.pccw.schedule.dto.report.Constants.GENERIC_CODE_CATEGORY;

import com.pccw.common.dto.email.RecipientGroup;
import com.pccw.schedule.dao.InsightDao;
import com.pccw.schedule.dto.*;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSourceUtils;
import org.springframework.stereotype.Repository;

@Repository
public class InsightDaoImpl implements InsightDao {

  private Logger log = LoggerFactory.getLogger(getClass());

  @Value("${decrypt.key}")
  private String key;

  private static final int HASH_LENGTH = 512;

  private final NamedParameterJdbcTemplate insightJdbcTemplate;

  private final String staffCCInfoBaseQuery =
      "SELECT tblStaffCCInfo.StaffNo,"
          + "aes_decrypt(CNDescription, UNHEX(SHA2(:decryptKey, :hashLength)))  AS CardNo,"
          + "aes_decrypt(CHDescription, UNHEX(SHA2(:decryptKey, :hashLength)))  AS CardHolderFirstName,"
          + "aes_decrypt(CHDescription2, UNHEX(SHA2(:decryptKey, :hashLength))) AS CardHolderLastName,"
          + "tblStaffCCInfo.Currency AS Currency,"
          + "tblStaffCCInfo.LoginName AS LoginName,"
          + "tblStaffCCInfo.Bank AS Bank,"
          + "tblStaffCCInfo.CardStatus AS CardStatus,"
          + "tblStaffCCInfo.ProgramCode AS ProgramCode,"
          + "tblStaffCCInfo.Type AS Type,"
          + "tblStaffCCInfo.EffectiveDate AS EffectiveDate,"
          + "tblStaffCCInfo.CreateDate AS CreateDate,"
          + "tblStaffCCInfo.Id AS ID,"
          + "tblGenericCode.Description AS CardStatusDescription "
          + "FROM tblStaffCCInfo "
          + "LEFT JOIN tblGenericCode ON tblStaffCCInfo.CardStatus = tblGenericCode.CodeValue "
          + "WHERE aes_decrypt(CNDescription, UNHEX(SHA2(:decryptKey, :hashLength))) IS NOT NULL "
          + "AND tblGenericCode.CodeType='ECBAMLCard' "
          + "AND tblGenericCode.CodeCat='Status' ";

  @Autowired
  public InsightDaoImpl(NamedParameterJdbcTemplate insightJdbcTemplate) {
    this.insightJdbcTemplate = insightJdbcTemplate;
  }

  @Override
  public List<ExpenseClaimDetail> getECsUsingTEOrPurchaseCardOnProcessDate(LocalDate date) {

    List<ExpenseClaimDetail> listEcWithStatusAandR = getECsUsingTEOrPurchaseCardWithStatusAandR();
    List<ExpenseClaimDetail> listEcWithStatusP =
        getECsUsingTEOrPurchaseCardWithStatusPOnProcessDate(date);

    listEcWithStatusAandR.addAll(listEcWithStatusP);

    return listEcWithStatusAandR;
  }

  private List<ExpenseClaimDetail> getECsUsingTEOrPurchaseCardWithStatusAandR() {
    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("codecat", GENERIC_CODE_CATEGORY);
    parameters.addValue("cardType", "BAML%");

    String query =
        "SELECT ec.ECRefNo, "
            + "ec.Requester, "
            + "CONCAT(si.StaffNameLast, ' ', si.StaffNameFirst, ' ', si.StaffNickname) AS StaffName, "
            + "si.Company, "
            + "gc.Description, "
            + "ec.CCID "
            + "FROM tblExpClaim ec "
            + "JOIN tblStaffInfo si ON ec.Requester = si.LoginName "
            + "JOIN tblGenericCode gc ON gc.CodeValue = ec.CorpCardType "
            + "WHERE ec.FormStatus IN ('A', 'R') "
            + "AND si.Company IS NOT NULL "
            + "AND gc.ActiveFlag = 1 "
            + "AND gc.codecat = :codecat "
            + "AND ec.CorpCardType LIKE :cardType";


    return insightJdbcTemplate.query(
        query,
        parameters,
        (rs, rowNum) ->
            new ExpenseClaimDetail(
                rs.getString("ECRefNo"),
                rs.getString("Company"),
                rs.getString("Requester"),
                rs.getString("StaffName"),
                rs.getString("CCID"),
                rs.getString("Description")));
  }

  /**
   * Get the date representation string to be used in the SQL query
   *
   * @param date The date for the query
   * @return String
   */
  public String getSqlQueryForDate(LocalDate date) {
    if (date == null) {
      // return yesterday by default
      return "NOW() - INTERVAL 1 DAY";
    } else {
      return String.format("'%s'", date.toString());
    }
  }

  private List<ExpenseClaimDetail> getECsUsingTEOrPurchaseCardWithStatusPOnProcessDate(
      LocalDate date) {
    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("codecat", GENERIC_CODE_CATEGORY);
    parameters.addValue("cardType", "BAML%");
    
    StringBuilder processDateCriteria = 
    		new StringBuilder("AND DATE(ec.ProcessDate) = ");
    if (date != null) {
    	processDateCriteria.append("DATE(:targetDate) ");
    	parameters.addValue("targetDate", date);
    } else {
    	processDateCriteria.append("DATE(NOW() - INTERVAL 1 DAY) ");
    }
    
    String query =
        "SELECT ec.ECRefNo, ec.Requester, "
            + "CONCAT(si.StaffNameLast, ' ', si.StaffNameFirst, ' ', si.StaffNickname) AS StaffName, "
            + "si.Company, gc.Description, ec.CCID "
            + "FROM tblExpClaim ec "
            + "JOIN tblStaffInfo si ON ec.Requester = si.LoginName "
            + "JOIN tblGenericCode gc ON gc.CodeValue = ec.CorpCardType "
            + "WHERE ec.FormStatus = 'P' "
            + processDateCriteria
            + "AND si.Company IS NOT NULL "
            + "AND gc.ActiveFlag = 1 "
            + "AND gc.codecat = :codecat "
            + "AND ec.CorpCardType LIKE :cardType ";

    return insightJdbcTemplate.query(
        query,
        parameters,
        (rs, rowNum) ->
            new ExpenseClaimDetail(
                rs.getString("ECRefNo"),
                rs.getString("Company"),
                rs.getString("Requester"),
                rs.getString("StaffName"),
                rs.getString("CCID"),
                rs.getString("Description")));
  }

  @Override
  public List<StaffCreditCardInfo> getAllStaffCCInfo() {
    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("decryptKey", key);
    parameters.addValue("hashLength", HASH_LENGTH);

    return buildStaffCCInfoListByQuery(staffCCInfoBaseQuery, parameters);
  }

  @Override
  public List<StaffCreditCardInfo> getAllStaffCCInfoByIDs(Set<Integer> staffCCInfoIDs) {
    if (staffCCInfoIDs == null || staffCCInfoIDs.isEmpty()) {
      return Collections.emptyList();
    }

    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("decryptKey", key);
    parameters.addValue("hashLength", HASH_LENGTH);
    parameters.addValue("staffCCInfoIDs", staffCCInfoIDs);

    String query = staffCCInfoBaseQuery + " AND tblStaffCCInfo.Id IN (:staffCCInfoIDs)";

    return buildStaffCCInfoListByQuery(query, parameters);
  }

  private List<StaffCreditCardInfo> buildStaffCCInfoListByQuery(
      String query, MapSqlParameterSource parameters) {
    return insightJdbcTemplate.query(
        query,
        parameters,
        (rs, rowNum) -> {
          StaffCreditCardInfo staffCreditCardInfo = new StaffCreditCardInfo();
          staffCreditCardInfo.setStaffNo(rs.getString("StaffNo"));
          staffCreditCardInfo.setLoginName(rs.getString("LoginName"));
          staffCreditCardInfo.setCardNo(rs.getString("CardNo"));
          staffCreditCardInfo.setCardHolderFirstName(rs.getString("CardHolderFirstName"));
          staffCreditCardInfo.setCardHolderLastName(rs.getString("CardHolderLastName"));
          staffCreditCardInfo.setCurrency(rs.getString("Currency"));
          staffCreditCardInfo.setCardType(rs.getString("Type"));
          staffCreditCardInfo.setCardStatus(rs.getString("CardStatus"));
          staffCreditCardInfo.setBank(rs.getString("Bank"));
          staffCreditCardInfo.setProgramCode(rs.getString("ProgramCode"));
          staffCreditCardInfo.setEffectiveDate(
              rs.getTimestamp("EffectiveDate").toLocalDateTime().toLocalDate());
          staffCreditCardInfo.setCreatedDate(
              rs.getTimestamp("CreateDate").toLocalDateTime().toLocalDate());
          staffCreditCardInfo.setId(rs.getLong("Id"));
          staffCreditCardInfo.setCardStatusDescription(rs.getString("CardStatusDescription"));
          return staffCreditCardInfo;
        });
  }

  @Override
  public Set<String> getRecipientAddressForJob(String jobName) {
    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("jobName", jobName);

    return new HashSet<>(
        insightJdbcTemplate.query(
            "SELECT email "
                + " FROM tblScheduleJobs job "
                + " JOIN tblJobsRecipients recipients ON job.id = recipients.jobid "
                + " WHERE jobname = :jobName",
            parameters,
            (rs, rowNum) -> rs.getString("email")));
  }

  @Override
  public List<RecipientGroup> getRecipientGroupForJob(String jobName) {
    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("jobName", jobName);

    return insightJdbcTemplate.query(
        "SELECT email ,emailtype "
            + " FROM tblScheduleJobs job "
            + " JOIN tblJobsRecipients recipients ON job.id = recipients.jobid "
            + " WHERE jobname = :jobName",
        parameters,
        (rs, rowNum) -> {
          return new RecipientGroup(rs.getString("emailtype"), rs.getString("email"));
        });
  }

  @Override
  public void batchInsertStaffCCInfo(List<StaffCreditCardInfo> staffCreditCardInfoList) {
    String insertQuery =
        "INSERT INTO tblStaffCCInfo (LoginName, StaffNo, Bank, ProgramCode, Type, CHDescription, CHDescription2, CNDescription, ReferenceID, Currency, CardStatus, EffectiveDate, CreateDate) "
            + " VALUES (:loginName, :staffNo, :bank, :programCode, :cardType, "
            + " aes_encrypt(:cardHolderFirstName, UNHEX(SHA2('"
            + key
            + "',  "
            + HASH_LENGTH
            + "))), "
            + " aes_encrypt(:cardHolderLastName, UNHEX(SHA2('"
            + key
            + "',  "
            + HASH_LENGTH
            + "))), "
            + " aes_encrypt(:cardNo, UNHEX(SHA2('"
            + key
            + "',  "
            + HASH_LENGTH
            + "))), "
            + ":cardNoLastFourDigits ,:currency, :cardStatus, :effectiveDate, :createdDate)";

    insightJdbcTemplate.batchUpdate(
        insertQuery, SqlParameterSourceUtils.createBatch(staffCreditCardInfoList));
  }

  @Override
  public void batchUpdateStaffCCInfo(List<StaffCreditCardInfo> staffCreditCardInfoList) {
    String updateQuery =
        "UPDATE tblStaffCCInfo"
            + " SET CHDescription  = aes_encrypt(:cardHolderFirstName, UNHEX(SHA2('"
            + key
            + "',  "
            + HASH_LENGTH
            + "))),"
            + "     CHDescription2 = aes_encrypt(:cardHolderLastName, UNHEX(SHA2('"
            + key
            + "',  "
            + HASH_LENGTH
            + "))),"
            + "     CNDescription  = aes_encrypt(:cardNo, UNHEX(SHA2('"
            + key
            + "',  "
            + HASH_LENGTH
            + "))),"
            + "     ReferenceID = :cardNoLastFourDigits, "
            + "     EffectiveDate  = STR_TO_DATE(:csvDateString, '%m/%d/%Y') ,"
            + "     CardStatus = :cardStatus "
            + "     WHERE StaffNo = :staffNo "
            + "     AND cast(aes_decrypt(CNDescription, UNHEX(SHA2('"
            + key
            + "', "
            + HASH_LENGTH
            + "))) as char(512)) = :cardNo "
            + "    AND Type = :cardType ";
    insightJdbcTemplate.batchUpdate(
        updateQuery, SqlParameterSourceUtils.createBatch(staffCreditCardInfoList));
  }

  @Override
  public List<StaffInfo> getStaffInfoByStaffNo(String staffNo) {
    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("staffNo", staffNo);

    String query =
        "SELECT StaffNo, LoginName, DateQuit" + " FROM tblStaffInfo" + " WHERE StaffNo = :staffNo";
    return insightJdbcTemplate.query(query, parameters, new BeanPropertyRowMapper(StaffInfo.class));
  }

  @Override
  public List<String> getAllStaffNosByCreditCardNoExceptGivenStaffNo(
      String creditcard, String staffno) {
    MapSqlParameterSource parameters = new MapSqlParameterSource();

    parameters.addValue("cardNo", creditcard);
    parameters.addValue("staffNo", staffno);
    parameters.addValue("decryptKey", key);
    parameters.addValue("hashLength", HASH_LENGTH);

    String query =
        "SELECT StaffNo FROM tblStaffCCInfo "
            + " WHERE StaffNo <> :staffNo AND   aes_decrypt(CNDescription, UNHEX(SHA2(:decryptKey, :hashLength))) = :cardNo ";
    return insightJdbcTemplate.query(
        query,
        parameters,
        (rs, rowNum) -> {
          return rs.getString("StaffNo");
        });
  }

  @Override
  public String getGenericCodeDescriptionByCodeTypeCodeCatAndCodeValue(
      String codeType, String codeCat, String codeValue) {
    MapSqlParameterSource parameters = new MapSqlParameterSource();

    parameters.addValue("codeType", codeType);
    parameters.addValue("codeCat", codeCat);
    parameters.addValue("codeValue", codeValue);

    String query =
        "SELECT Description "
            + "FROM tblGenericCode "
            + "WHERE CodeType = :codeType "
            + "AND  CodeCat = :codeCat "
            + "AND codeValue = :codeValue "
            + "AND ActiveFlag = 1 "
            + "ORDER BY Sequence "
            + "LIMIT 1";
    String code = insightJdbcTemplate.queryForObject(query, parameters, String.class);
    log.debug(String.format("Executed SQL : %s", query), code);
    return code;
  }

  @Override
  public int insertImportLog(ImportLog log) {
    SqlParameterSource params =
        new MapSqlParameterSource()
            .addValue("staffNo", log.getImportStaffNo())
            .addValue("programCode", log.getImportProgramCode())
            .addValue("accountNumber", log.getImportAccountNumber())
            .addValue("accountStatus", log.getImportAccountStatus())
            .addValue("accountEffectiveDate", log.getImportAccountEffectiveDate())
            .addValue("failedReason", log.getImportFailedReason())
            .addValue("rowNum", log.getImportRowNumber())
            .addValue("accountType", log.getImportAccountType());
    final int update =
        insightJdbcTemplate.update(
            "INSERT INTO tblECImportCCLog (import_program_code, import_staff_no, "
                + "import_account_number, import_account_status, "
                + "import_account_effective_date, import_failed_reason, import_row_number, "
                + "import_account_type, created_at) "
                + "VALUES(:programCode, :staffNo, :accountNumber, :accountStatus, "
                + ":accountEffectiveDate, :failedReason, :rowNum, :accountType, NOW())",
            params);
    return update;
  }

  @Override
  public List<ImportLog> getAllImportLogsCreatedRecentDays(int days) {
    SqlParameterSource params = new MapSqlParameterSource().addValue("days", days);
    return insightJdbcTemplate.query(
        "SELECT tblECImportCCLog.*, "
            + "tblGenericCode.Description AS import_account_status_description "
            + "FROM tblECImportCCLog "
            + "LEFT JOIN tblGenericCode "
            + "ON tblGenericCode.CodeValue = tblECImportCCLog.import_account_status "
            + "WHERE tblGenericCode.CodeType = 'ECBAMLCard' "
            + "AND tblGenericCode.CodeCat = 'Status' "
            + "AND tblECImportCCLog.created_at >= DATE_ADD(CURDATE(), INTERVAL -:days DAY);",
        params,
        new BeanPropertyRowMapper<ImportLog>(ImportLog.class));
  }

  @Override
  public List<ImportLog> findQuitStaffAndCreditCardLog(ImportLog il) {
    SqlParameterSource params =
        new MapSqlParameterSource()
            .addValue("progCode", il.getImportProgramCode())
            .addValue("cardType", il.getImportAccountType())
            .addValue("staffNo", il.getImportStaffNo())
            .addValue("accountNum", il.getImportAccountNumber())
            .addValue("status", il.getImportAccountStatus())
            .addValue("reason", il.getImportFailedReason());
    return insightJdbcTemplate.query(
        "SELECT tblECImportCCLog.*, "
            + "tblGenericCode.Description AS import_account_status_description "
            + "FROM tblECImportCCLog "
            + "LEFT JOIN tblGenericCode "
            + "ON tblGenericCode.CodeValue = tblECImportCCLog.import_account_status "
            + "WHERE tblGenericCode.CodeType = 'ECBAMLCard' "
            + "AND tblGenericCode.CodeCat = 'Status' "
            + "AND tblECImportCCLog.import_program_code = :progCode "
            + "AND tblECImportCCLog.import_account_type = :cardType "
            + "AND tblECImportCCLog.import_staff_no = :staffNo "
            + "AND tblECImportCCLog.import_account_number = :accountNum "
            + "AND tblECImportCCLog.import_account_status = :status "
            + "AND tblECImportCCLog.import_failed_reason = :reason "
            + "ORDER BY tblECImportCCLog.created_at DESC",
        params,
        new BeanPropertyRowMapper<ImportLog>(ImportLog.class));
  }

  @Override
  public List<Disbursement> getDisbursementsForCompanyAndECsPostedOnDate(List<ExpenseClaimDetail> ecs, LocalDate date) {
    MapSqlParameterSource parameters = new MapSqlParameterSource();
    parameters.addValue("ecRefNOs", ecs.stream().map(ExpenseClaimDetail::getEcRefNo).collect(Collectors.toSet()));

    LocalDateTime start;
    LocalDateTime end;

    if (date != null) {
      start = date.atStartOfDay();
      end = date.plusDays(1L).atStartOfDay().minusSeconds(1L);

      parameters.addValue("postedDateStart", Timestamp.valueOf(start));
      parameters.addValue("postedDateEnd",  Timestamp.valueOf(end));

      log.info("getting epicor payments between {} and {}", start, end);
    }

    String query =
            "select PaymentNum, PaymentAmt, PaymentCurrencyCode, InvoiceNum, VoucherNum, VendorCode, PaymentPostDate, PaymentDate, VendorName "
                    + "from tblEpicorECPayment "
                    + "where PaymentPosted = 1 "
                    + "and InvoiceNum in (:ecRefNOs) "
                    + (date != null ?
                    "and PaymentPostDate between :postedDateStart and :postedDateEnd " :
                    "and DATE(PaymentPostDate) = DATE(SUBDATE(NOW(),1))");

    log.debug("query = " + query);

    return insightJdbcTemplate
            .query(
                    query,
                    parameters,
                    (rs, rowNum) -> {
                      String disbursementCurrency = rs.getString("PaymentCurrencyCode");
                      String ecRefNo = rs.getString("InvoiceNum");
                      Optional<ExpenseClaimDetail> expenseClaimDetail =
                              ecs.stream().filter(ec -> ec.getEcRefNo().equals(ecRefNo)).findFirst();
                      if (expenseClaimDetail.isPresent()
                              && disbursementCurrency.equals(expenseClaimDetail.get().getCurrencyCode())) {

                        return Disbursement.Builder.aDisbursement()
                                .withDisbursementNo(rs.getString("PaymentNum"))
                                .withAmount(rs.getBigDecimal("PaymentAmt"))
                                .withCurrencyCode(disbursementCurrency)
                                .withEcRefNo(ecRefNo)
                                .withVoucherNo(rs.getString("VoucherNum"))
                                .withVendorCode(rs.getString("VendorCode"))
                                .withVendorName(rs.getString("VendorName"))
                                .withPaymentDate(rs.getDate("PaymentDate").toLocalDate())
                                .withPostDate(rs.getDate("PaymentPostDate").toLocalDate())
                                .build();
                      } else {
                        return null;
                      }
                    })
            .stream()
            .filter(Objects::nonNull)
            .collect(Collectors.toList());
  }
}
