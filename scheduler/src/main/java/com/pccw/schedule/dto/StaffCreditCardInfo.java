package com.pccw.schedule.dto;

import com.pccw.schedule.util.MaskUtil;
import java.time.LocalDate;
import org.apache.commons.lang3.StringUtils;

public class StaffCreditCardInfo {

  private String staffNo;
  private String loginName;
  private String cardNo;
  private String cardHolderFirstName;
  private String cardHolderLastName;
  private String currency;
  private String cardType;
  private String cardStatus;
  private String cardStatusDescription;
  private String bank;
  private String programCode;
  private String companyCode;
  private LocalDate effectiveDate;
  private LocalDate createdDate;
  private String csvDateString;
  private long csvRowNumber;
  private long id;

  public String getStaffNo() {
    return staffNo;
  }

  public void setStaffNo(String staffNo) {
    this.staffNo = staffNo;
  }

  public String getLoginName() {
    return loginName;
  }

  public void setLoginName(String loginName) {
    this.loginName = loginName;
  }

  public String getCardNo() {
    return cardNo;
  }

  public void setCardNo(String cardNo) {
    this.cardNo = cardNo;
  }

  public String getMaskedCardNo() {
    return MaskUtil.mask(cardNo, 4, "X", true);
  }

  public String getCardNoLastFourDigits() {
    return StringUtils.substring(cardNo, cardNo.length() - 4);
  }

  public String getCardHolderFirstName() {
    return cardHolderFirstName;
  }

  public void setCardHolderFirstName(String cardHolderFirstName) {
    this.cardHolderFirstName = cardHolderFirstName;
  }

  public String getCardHolderLastName() {
    return cardHolderLastName;
  }

  public void setCardHolderLastName(String cardHolderLastName) {
    this.cardHolderLastName = cardHolderLastName;
  }

  public String getCurrency() {
    return currency;
  }

  public void setCurrency(String currency) {
    this.currency = currency;
  }

  public String getCardType() {
    return cardType;
  }

  public void setCardType(String cardType) {
    this.cardType = cardType;
  }

  public String getCardStatus() {
    return cardStatus;
  }

  public void setCardStatus(String cardStatus) {
    this.cardStatus = cardStatus;
  }

  public String getBank() {
    return bank;
  }

  public void setBank(String bank) {
    this.bank = bank;
  }

  public String getProgramCode() {
    return programCode;
  }

  public void setProgramCode(String programCode) {
    this.programCode = programCode;
  }

  public LocalDate getEffectiveDate() {
    return effectiveDate;
  }

  public void setEffectiveDate(LocalDate effectiveDate) {
    this.effectiveDate = effectiveDate;
  }

  public LocalDate getCreatedDate() {
    return createdDate;
  }

  public void setCreatedDate(LocalDate createdDate) {
    this.createdDate = createdDate;
  }

  public String getCompanyCode() {
    return companyCode;
  }

  public void setCompanyCode(String companyCode) {
    this.companyCode = companyCode;
  }

  public long getCsvRowNumber() {
    return csvRowNumber;
  }

  public void setCsvRowNumber(long csvRowNumber) {
    this.csvRowNumber = csvRowNumber;
  }

  public String getCsvDateString() {
    return csvDateString;
  }

  public void setCsvDateString(String csvDateString) {
    this.csvDateString = csvDateString;
  }

  public long getId() {
    return id;
  }

  public void setId(long id) {
    this.id = id;
  }

  public String getCardStatusDescription() {
    return cardStatusDescription;
  }

  public void setCardStatusDescription(String cardStatusDescription) {
    this.cardStatusDescription = cardStatusDescription;
  }
}
