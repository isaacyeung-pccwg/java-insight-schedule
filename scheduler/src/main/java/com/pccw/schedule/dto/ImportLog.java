package com.pccw.schedule.dto;

import java.sql.Timestamp;

public class ImportLog {

  private long id;
  private String importProgramCode;
  private String importStaffNo;
  private String importAccountNumber;
  private String importAccountStatus;
  private String importAccountStatusDescription;
  private String importFailedReason;
  private Timestamp importAccountEffectiveDate;
  private long importRowNumber;
  private String importAccountType;
  private Timestamp createdAt;
  private Timestamp updatedAt;

  public long getId() {
    return id;
  }

  public void setId(long id) {
    this.id = id;
  }

  public String getImportProgramCode() {
    return importProgramCode;
  }

  public void setImportProgramCode(String importProgramCode) {
    this.importProgramCode = importProgramCode;
  }

  public String getImportStaffNo() {
    return importStaffNo;
  }

  public void setImportStaffNo(String importStaffNo) {
    this.importStaffNo = importStaffNo;
  }

  public String getImportAccountNumber() {
    return importAccountNumber;
  }

  public void setImportAccountNumber(String importAccountNumber) {
    this.importAccountNumber = importAccountNumber;
  }

  public String getImportAccountStatus() {
    return importAccountStatus;
  }

  public void setImportAccountStatus(String importAccountStatus) {
    this.importAccountStatus = importAccountStatus;
  }

  public String getImportAccountStatusDescription() {
    return importAccountStatusDescription;
  }

  public void setImportAccountStatusDescription(String importAccountStatusDescription) {
    this.importAccountStatusDescription = importAccountStatusDescription;
  }

  public String getImportFailedReason() {
    return importFailedReason;
  }

  public void setImportFailedReason(String importFailedReason) {
    this.importFailedReason = importFailedReason;
  }

  public Timestamp getImportAccountEffectiveDate() {
    return importAccountEffectiveDate;
  }

  public void setImportAccountEffectiveDate(Timestamp importAccountEffectiveDate) {
    this.importAccountEffectiveDate = importAccountEffectiveDate;
  }

  public long getImportRowNumber() {
    return importRowNumber;
  }

  public void setImportRowNumber(long importRowNumber) {
    this.importRowNumber = importRowNumber;
  }

  public String getImportAccountType() {
    return importAccountType;
  }

  public void setImportAccountType(String importAccountType) {
    this.importAccountType = importAccountType;
  }

  public Timestamp getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Timestamp createdAt) {
    this.createdAt = createdAt;
  }

  public Timestamp getUpdatedAt() {
    return updatedAt;
  }

  public void setUpdatedAt(Timestamp updatedAt) {
    this.updatedAt = updatedAt;
  }
}
