package com.pccw.schedule.dto;

public class ExpenseClaimDetail {

  private String ecRefNo;
  private String companyCode;
  private String requester;
  private String staffName;
  private String ccInfoId;
  private String currencyCode;

  public ExpenseClaimDetail(
      String ecRefNo,
      String companyNo,
      String requester,
      String staffName,
      String ccInfoId,
      String currencyCode) {
    this.ecRefNo = ecRefNo;
    this.companyCode = companyNo;
    this.requester = requester;
    this.staffName = staffName;
    this.ccInfoId = ccInfoId;
    this.currencyCode = currencyCode;
  }

  public String getStaffName() {
    return staffName;
  }

  public String getEcRefNo() {
    return ecRefNo;
  }

  public String getCompanyCode() {
    return companyCode;
  }

  public String getRequester() {
    return requester;
  }

  public String getCurrencyCode() {
    return currencyCode;
  }

  public String getCcInfoId() {
    return ccInfoId;
  }
}
