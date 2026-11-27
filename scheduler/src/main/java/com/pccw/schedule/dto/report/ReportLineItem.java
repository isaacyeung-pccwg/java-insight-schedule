package com.pccw.schedule.dto.report;

import java.math.BigDecimal;

public class ReportLineItem {

  private String cardNo;
  private String cardHolderName;
  private BigDecimal amount;
  private String ecRefNo;
  private String requester;
  private String staffName;

  public String getEcRefNo() {
    return ecRefNo;
  }

  public String getRequester() {
    return requester;
  }

  public String getCardNo() {
    return cardNo;
  }

  public BigDecimal getAmount() {
    return amount;
  }

  public String getCardHolderName() {
    return cardHolderName;
  }

  public String getStaffName() {
    return staffName;
  }

  public static final class Builder {

    private String cardNo;
    private String cardHolderName;
    private BigDecimal amount;
    private String ecRefNo;
    private String requester;
    private String staffName;

    private Builder() {}

    public static Builder aReportLineItem() {
      return new Builder();
    }

    public Builder withCardNo(String cardNo) {
      this.cardNo = cardNo;
      return this;
    }

    public Builder withCardHolderName(String cardHolderName) {
      this.cardHolderName = cardHolderName;
      return this;
    }

    public Builder withAmount(BigDecimal amount) {
      this.amount = amount;
      return this;
    }

    public Builder withEcRefNo(String ecRefNo) {
      this.ecRefNo = ecRefNo;
      return this;
    }

    public Builder withRequester(String requester) {
      this.requester = requester;
      return this;
    }

    public Builder withStaffName(String staffName) {
      this.staffName = staffName;
      return this;
    }

    public ReportLineItem build() {
      ReportLineItem reportLineItem = new ReportLineItem();
      reportLineItem.staffName = this.staffName;
      reportLineItem.requester = this.requester;
      reportLineItem.amount = this.amount;
      reportLineItem.cardHolderName = this.cardHolderName;
      reportLineItem.cardNo = this.cardNo;
      reportLineItem.ecRefNo = this.ecRefNo;
      return reportLineItem;
    }
  }
}
