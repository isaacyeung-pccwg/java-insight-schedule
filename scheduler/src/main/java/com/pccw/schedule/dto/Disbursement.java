package com.pccw.schedule.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Disbursement {

  private String disbursementNo;
  private BigDecimal amount;
  private String currencyCode;
  private String ecRefNo;
  private String voucherNo;
  private String vendorCode;
  private String vendorName;
  private LocalDate paymentDate;
  private LocalDate postDate;

  public String getDisbursementNo() {
    return disbursementNo;
  }

  public BigDecimal getAmount() {
    return amount;
  }

  public String getCurrencyCode() {
    return currencyCode;
  }

  public String getEcRefNo() {
    return ecRefNo;
  }

  public String getVoucherNo() {
    return voucherNo;
  }

  public String getVendorCode() {
    return vendorCode;
  }

  public String getVendorName() {
    return vendorName;
  }

  public LocalDate getPaymentDate() {
    return paymentDate;
  }

  public LocalDate getPostDate() {
    return postDate;
  }

  public static final class Builder {

    private String disbursementNo;
    private BigDecimal amount;
    private String currencyCode;
    private String ecRefNo;
    private String voucherNo;
    private String vendorCode;
    private String vendorName;
    private LocalDate paymentDate;
    private LocalDate postDate;

    private Builder() {}

    public static Builder aDisbursement() {
      return new Builder();
    }

    public Builder withDisbursementNo(String disbursementNo) {
      this.disbursementNo = disbursementNo;
      return this;
    }

    public Builder withAmount(BigDecimal amount) {
      this.amount = amount;
      return this;
    }

    public Builder withCurrencyCode(String currencyCode) {
      this.currencyCode = currencyCode;
      return this;
    }

    public Builder withEcRefNo(String ecRefNo) {
      this.ecRefNo = ecRefNo;
      return this;
    }

    public Builder withVoucherNo(String voucherNo) {
      this.voucherNo = voucherNo;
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

    public Builder withPaymentDate(LocalDate paymentDate) {
      this.paymentDate = paymentDate;
      return this;
    }

    public Builder withPostDate(LocalDate postDate) {
      this.postDate = postDate;
      return this;
    }

    public Disbursement build() {
      Disbursement disbursement = new Disbursement();
      disbursement.ecRefNo = this.ecRefNo;
      disbursement.voucherNo = this.voucherNo;
      disbursement.currencyCode = this.currencyCode;
      disbursement.vendorName = this.vendorName;
      disbursement.disbursementNo = this.disbursementNo;
      disbursement.vendorCode = this.vendorCode;
      disbursement.postDate = this.postDate;
      disbursement.amount = this.amount;
      disbursement.paymentDate = this.paymentDate;
      return disbursement;
    }
  }
}
