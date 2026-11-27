package com.pccw.schedule.dto;

import java.sql.Timestamp;

public class StaffInfo {

  private String staffNameFirst;
  private String staffNameLast;
  private String title;
  private String email;
  private String staffNo;
  private String loginName;
  private Timestamp dateQuit;

  public String getStaffNameFirst() {
    return staffNameFirst;
  }

  public void setStaffNameFirst(String staffNameFirst) {
    this.staffNameFirst = staffNameFirst;
  }

  public String getStaffNameLast() {
    return staffNameLast;
  }

  public void setStaffNameLast(String staffNameLast) {
    this.staffNameLast = staffNameLast;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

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

  public Timestamp getDateQuit() {
    return dateQuit;
  }

  public void setDateQuit(Timestamp dateQuit) {
    this.dateQuit = dateQuit;
  }
}
