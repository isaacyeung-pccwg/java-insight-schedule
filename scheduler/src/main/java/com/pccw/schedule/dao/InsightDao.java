package com.pccw.schedule.dao;

import com.pccw.common.dto.email.RecipientGroup;
import com.pccw.schedule.dto.*;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Set;

public interface InsightDao {

  List<ExpenseClaimDetail> getECsUsingTEOrPurchaseCardOnProcessDate(LocalDate date);

  List<StaffCreditCardInfo> getAllStaffCCInfo();

  List<StaffCreditCardInfo> getAllStaffCCInfoByIDs(Set<Integer> staffCCInfoIDs);

  Set<String> getRecipientAddressForJob(String jobName);

  List<RecipientGroup> getRecipientGroupForJob(String jobName);

  void batchInsertStaffCCInfo(List<StaffCreditCardInfo> staffCreditCardInfoList);

  void batchUpdateStaffCCInfo(List<StaffCreditCardInfo> staffCreditCardInfoList);

  List<StaffInfo> getStaffInfoByStaffNo(String staffNo);

  List<String> getAllStaffNosByCreditCardNoExceptGivenStaffNo(String cardno, String staffNo);

  String getGenericCodeDescriptionByCodeTypeCodeCatAndCodeValue(
      String codeType, String codeCat, String codeValue);

  int insertImportLog(ImportLog log);

  List<ImportLog> getAllImportLogsCreatedRecentDays(int days);

  List<ImportLog> findQuitStaffAndCreditCardLog(ImportLog il);

    List<Disbursement> getDisbursementsForCompanyAndECsPostedOnDate(List<ExpenseClaimDetail> ecs, LocalDate date);
}
