package com.pccw.schedule.dto.report;

import java.time.LocalDate;
import java.util.List;
import java.util.StringJoiner;

public class RemittanceReport {

  private String companyCode;
  private String currencyCode;
  private String vendorCode;
  private String vendorName;
  private String disbursementId;
  private LocalDate paymentDate;
  private LocalDate postDate;

  private List<ReportLineItem> lineItems;

  public String getVendorCode() {
    return vendorCode;
  }

  public String getVendorName() {
    return vendorName;
  }

  public String getDisbursementId() {
    return disbursementId;
  }

  public LocalDate getPaymentDate() {
    return paymentDate;
  }

  public LocalDate getPostDate() {
    return postDate;
  }

  public List<ReportLineItem> getLineItems() {
    return lineItems;
  }

  public String getCurrencyCode() {
    return currencyCode;
  }

  public String getCompanyCode() {
    return companyCode;
  }

  public static final class Builder {

    private String companyCode;
    private String currencyCode;
    private String vendorCode;
    private String vendorName;
    private String disbursementId;
    private LocalDate paymentDate;
    private LocalDate postDate;
    private List<ReportLineItem> lineItems;

    private Builder() {}

    public static Builder aReport() {
      return new Builder();
    }

    public Builder withCurrencyCode(String currencyCode) {
      this.currencyCode = currencyCode;
      return this;
    }

    public Builder withCompanyCode(String companyCode) {
      this.companyCode = companyCode;
      return this;
    }

    public Builder withVendorCode(String vendorCode) {
      this.vendorCode = vendorCode;
      return this;
    }

    public Builder withVendorName(String vendorName) {
      this.vendorName = vendorName;
      return this;
    }

    public Builder withDisbursementId(String disbursementId) {
      this.disbursementId = disbursementId;
      return this;
    }

    public Builder withPaymentDate(LocalDate paymentDate) {
      this.paymentDate = paymentDate;
      return this;
    }

    public Builder withPostDate(LocalDate postDate) {
      this.postDate = postDate;
      return this;
    }

    public Builder withLineItems(List<ReportLineItem> lineItems) {
      this.lineItems = lineItems;
      return this;
    }

    public RemittanceReport build() {
      RemittanceReport report = new RemittanceReport();
      report.disbursementId = this.disbursementId;
      report.companyCode = this.companyCode;
      report.currencyCode = this.currencyCode;
      report.lineItems = this.lineItems;
      report.vendorCode = this.vendorCode;
      report.vendorName = this.vendorName;
      report.paymentDate = this.paymentDate;
      report.postDate = this.postDate;
      return report;
    }
  }

  @Override
  public String toString() {
    return new StringJoiner(", ", RemittanceReport.class.getSimpleName() + "[", "]")
        .add("companyCode='" + companyCode + "'")
        .add("currencyCode='" + currencyCode + "'")
        .add("vendorCode='" + vendorCode + "'")
        .add("vendorName='" + vendorName + "'")
        .add("disbursementId='" + disbursementId + "'")
        .add("paymentDate=" + paymentDate)
        .add("postDate=" + postDate)
        .add("lineItems=" + lineItems)
        .toString();
  }
}
