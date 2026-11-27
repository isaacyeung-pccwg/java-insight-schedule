package com.pccw.schedule.dto.report;

import com.pccw.common.model.ErrorResult;
import com.pccw.common.model.ExpiredErrorResult;
import com.pccw.schedule.dto.StaffCreditCardInfo;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ImportCCInfoJobReport {

  private String fileName;
  private LocalDate fileCreationDate;
  private Integer noOfSaved;
  private Integer noOfUpdated;

  private Integer noOfUnMatched;
  private Integer total;
  private LocalDate importDate;
  private List<ErrorResult<StaffCreditCardInfo>> errorResultList;
  private List<ExpiredErrorResult<StaffCreditCardInfo>> expiredErrorResultList;

  public String getFileName() {
    return fileName;
  }

  public LocalDate getFileCreationDate() {
    return fileCreationDate;
  }

  public Integer getNoOfSaved() {
    return noOfSaved;
  }

  public Integer getNoOfUpdated() {
    return noOfUpdated;
  }

  public Integer getNoOfUnMatched() {
    return noOfUnMatched;
  }

  public Integer getTotal() {
    return total;
  }

  public LocalDate getImportDate() {
    return importDate;
  }

  public List<ErrorResult<StaffCreditCardInfo>> getErrorResultList() {
    return errorResultList;
  }

  public List<ExpiredErrorResult<StaffCreditCardInfo>> getExpiredErrorResultList() {
    return expiredErrorResultList;
  }

  public static final class ImportCCInfoJobReportBuilder {

    private String fileName;
    private LocalDate fileCreationDate;
    private Integer noOfSaved;
    private Integer noOfUpdated;
    private Integer noOfUnMatched;
    private Integer total;
    private LocalDate importDate;
    private List<ErrorResult<StaffCreditCardInfo>> errorResultList;
    private List<ExpiredErrorResult<StaffCreditCardInfo>> expiredErrorResultList;

    private ImportCCInfoJobReportBuilder() {
      errorResultList = new ArrayList<>();
      expiredErrorResultList = new ArrayList<>();
    }

    public static ImportCCInfoJobReportBuilder anImportCCInfoJobReport() {
      return new ImportCCInfoJobReportBuilder();
    }

    public ImportCCInfoJobReportBuilder withFileName(String fileName) {
      this.fileName = fileName;
      return this;
    }

    public ImportCCInfoJobReportBuilder withFileCreationDate(LocalDate fileCreationDate) {
      this.fileCreationDate = fileCreationDate;
      return this;
    }

    public ImportCCInfoJobReportBuilder withNoOfSaved(Integer noOfSaved) {
      this.noOfSaved = noOfSaved;
      return this;
    }

    public ImportCCInfoJobReportBuilder withNoOfUpdated(Integer noOfUpdated) {
      this.noOfUpdated = noOfUpdated;
      return this;
    }

    public ImportCCInfoJobReportBuilder withNoOfUnMatched(Integer noOfUnMatched) {
      this.noOfUnMatched = noOfUnMatched;
      return this;
    }

    public ImportCCInfoJobReportBuilder withTotal(Integer total) {
      this.total = total;
      return this;
    }

    public ImportCCInfoJobReportBuilder withImportDate(LocalDate importDate) {
      this.importDate = importDate;
      return this;
    }

    public ImportCCInfoJobReportBuilder withErrorResultList(
        List<ErrorResult<StaffCreditCardInfo>> errorResultList) {
      this.errorResultList = errorResultList;
      return this;
    }

    public ImportCCInfoJobReportBuilder withExpiredErrorResultList(
        List<ExpiredErrorResult<StaffCreditCardInfo>> expiredErrorResultList) {
      this.expiredErrorResultList = expiredErrorResultList;
      return this;
    }

    public ImportCCInfoJobReport build() {
      ImportCCInfoJobReport importCCInfoJobReport = new ImportCCInfoJobReport();
      importCCInfoJobReport.fileName = this.fileName;
      importCCInfoJobReport.noOfUpdated = this.noOfUpdated;
      importCCInfoJobReport.noOfUnMatched = this.noOfUnMatched;
      importCCInfoJobReport.fileCreationDate = this.fileCreationDate;
      importCCInfoJobReport.errorResultList = this.errorResultList;
      importCCInfoJobReport.total = this.total;
      importCCInfoJobReport.noOfSaved = this.noOfSaved;
      importCCInfoJobReport.importDate = this.importDate;
      importCCInfoJobReport.expiredErrorResultList = this.expiredErrorResultList;
      return importCCInfoJobReport;
    }
  }
}
