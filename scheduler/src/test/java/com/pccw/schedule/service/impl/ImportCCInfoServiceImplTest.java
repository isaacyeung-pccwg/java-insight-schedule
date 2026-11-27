package com.pccw.schedule.service.impl;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pccw.common.exception.BadFileException;
import com.pccw.common.model.AbstractResult;
import com.pccw.common.model.ErrorResult;
import com.pccw.common.model.SuccesfulResult;
import com.pccw.schedule.dao.InsightDao;
import com.pccw.schedule.dto.StaffCreditCardInfo;
import com.pccw.schedule.dto.StaffInfo;
import com.pccw.schedule.factory.TestReportFactory;
import com.pccw.schedule.util.ImportCCJobUtil;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.stubbing.Answer;
import org.springframework.beans.BeanUtils;
import org.springframework.core.io.ClassPathResource;

@ExtendWith(MockitoExtension.class)
// this shouldn't be required once https://github.com/junit-team/junit5/issues/1684 released
@Execution(ExecutionMode.SAME_THREAD)
class ImportCCInfoServiceImplTest {

  @InjectMocks ImportCCInfoServiceImpl importCCInfoService;

  @Mock private InsightDao insightDao;

  private static Path csvPath;

  @BeforeAll
  static void setUp() throws IOException {
    csvPath = new ClassPathResource("/PCCW1001429_20190117000000.csv").getFile().toPath();
  }

  @Test
  void findLatestCSV() throws Exception {
    String testFileSuffix = ".test.csv";
    Path file1 = null;
    Path file2 = null;
    try {
      file1 = Files.createTempFile("Test-", testFileSuffix);
      Thread.sleep(1000);
      file2 = Files.createTempFile("Test2-", testFileSuffix);

      Path latestFile =
          importCCInfoService.findLatestCSVFile(file1.getParent().toString(), testFileSuffix);
      assertThat(latestFile, equalTo(file2));
    } finally {
      Files.deleteIfExists(file1);
      Files.deleteIfExists(file2);
    }
  }

  @Test
  void findLatestCSV_bad_file() {
    assertThrows(
        BadFileException.class,
        () -> importCCInfoService.findLatestCSVFile("bad file", ".test.csv"));
  }

  @Test
  void readCCInfoFromCSV() {
    String staffNo1 = "98765432";
    String staffNo2 = "00544494";

    // 2 login name with same staff no
    List<StaffInfo> staff1 = new ArrayList<>();
    staff1.add(TestReportFactory.createStaffInfo(staffNo1));
    staff1.add(TestReportFactory.createStaffInfo(staffNo1));

    List<StaffInfo> staff2 = new ArrayList<>();
    staff2.add(TestReportFactory.createStaffInfo(staffNo2));

    when(insightDao.getStaffInfoByStaffNo(anyString()))
        .thenAnswer(
            (Answer<List<StaffInfo>>)
                invocation -> {
                  if (invocation.getArgument(0).toString().equals(staffNo1)) {
                    return staff1;
                  } else if (invocation.getArgument(0).toString().equals(staffNo2)) {
                    return staff2;
                  } else {
                    return Collections.emptyList();
                  }
                });

    List<AbstractResult<StaffCreditCardInfo>> ccInfoList =
        importCCInfoService.readCCInfoFromCSV(csvPath);

    List<SuccesfulResult<StaffCreditCardInfo>> ccInfoSuccessList =
        ImportCCJobUtil.getSuccessResult(ccInfoList);
    List<ErrorResult<StaffCreditCardInfo>> ccInfoFailureList =
        ImportCCJobUtil.getErrorResult(ccInfoList);

    assertThat(ccInfoList, hasSize(6));
    assertThat(ccInfoSuccessList, hasSize(2));
    assertThat(
        ccInfoSuccessList,
        everyItem(hasProperty("result", hasProperty("loginName", notNullValue()))));
    assertThat(
        ccInfoSuccessList, everyItem(hasProperty("result", hasProperty("cardNo", notNullValue()))));

    assertThat(ccInfoFailureList, hasSize(4));
  }

  @Test
  void readCCInfoFromCSV_bad_csv() {
    assertThrows(
        BadFileException.class,
        () ->
            importCCInfoService.readCCInfoFromCSV(
                new ClassPathResource("/bad.csv").getFile().toPath()));
  }

  @Test
  void saveOrUpdateCCInfo_saveOnly() {
    List<StaffCreditCardInfo> allCCInfo = TestReportFactory.createStaffCCInfo(3);
    when(insightDao.getAllStaffCCInfo()).thenReturn(allCCInfo);

    List<StaffCreditCardInfo> ccInfoToSave = TestReportFactory.createStaffCCInfo(3);
    StaffCreditCardInfo ccInfoToSaveWithSameStaffNo = new StaffCreditCardInfo();
    BeanUtils.copyProperties(allCCInfo.get(2), ccInfoToSaveWithSameStaffNo, "cardNo");
    ccInfoToSaveWithSameStaffNo.setCardNo(RandomStringUtils.randomNumeric(16));
    ccInfoToSave.add(ccInfoToSaveWithSameStaffNo);

    importCCInfoService.saveOrUpdateCCInfo(
        ccInfoToSave.stream().map(SuccesfulResult::new).collect(Collectors.toList()), csvPath);

    ArgumentCaptor<List<StaffCreditCardInfo>> captor = ArgumentCaptor.forClass(List.class);
    verify(insightDao, times(1)).batchInsertStaffCCInfo(captor.capture());

    List<StaffCreditCardInfo> savedCC = captor.getValue();
    assertIterableEquals(ccInfoToSave, savedCC);
  }

  @Test
  void saveOrUpdateCCInfo_updateOnly() {
    List<StaffCreditCardInfo> allCCInfo = TestReportFactory.createStaffCCInfo(2);
    when(insightDao.getAllStaffCCInfo()).thenReturn(allCCInfo);

    List<StaffCreditCardInfo> ccInfoToUpdate = new ArrayList<>();
    StaffCreditCardInfo cc1 = new StaffCreditCardInfo();
    BeanUtils.copyProperties(allCCInfo.get(0), cc1);
    cc1.setEffectiveDate(LocalDate.now().minusMonths(1));
    StaffCreditCardInfo cc2 = new StaffCreditCardInfo();
    BeanUtils.copyProperties(allCCInfo.get(1), cc2);
    cc2.setEffectiveDate(LocalDate.now().minusMonths(1));
    ccInfoToUpdate.add(cc1);
    ccInfoToUpdate.add(cc2);

    importCCInfoService.saveOrUpdateCCInfo(
        ccInfoToUpdate.stream().map(SuccesfulResult::new).collect(Collectors.toList()), csvPath);

    ArgumentCaptor<List<StaffCreditCardInfo>> captor = ArgumentCaptor.forClass(List.class);
    verify(insightDao, times(1)).batchUpdateStaffCCInfo(captor.capture());
    verify(insightDao, times(0)).batchInsertStaffCCInfo(anyList());

    List<StaffCreditCardInfo> updated = captor.getValue();
    assertIterableEquals(ccInfoToUpdate, updated);
  }

  @Test
  void saveOrUpdateCCInfo() {
    List<StaffCreditCardInfo> allCCInfo = TestReportFactory.createStaffCCInfo(3);
    when(insightDao.getAllStaffCCInfo()).thenReturn(allCCInfo);

    List<StaffCreditCardInfo> ccInfoToSave = TestReportFactory.createStaffCCInfo(3);
    StaffCreditCardInfo ccInfoToUpdate = TestReportFactory.createStaffCCInfo(1).get(0);
    ccInfoToUpdate.setCardNo(allCCInfo.get(0).getCardNo());
    ccInfoToUpdate.setStaffNo(allCCInfo.get(0).getStaffNo());
    List<StaffCreditCardInfo> ccInfoToSaveAndUpdate = new ArrayList<>(ccInfoToSave);
    ccInfoToSaveAndUpdate.add(ccInfoToUpdate);

    importCCInfoService.saveOrUpdateCCInfo(
        ccInfoToSaveAndUpdate.stream().map(SuccesfulResult::new).collect(Collectors.toList()),
        csvPath);

    ArgumentCaptor<List<StaffCreditCardInfo>> captor = ArgumentCaptor.forClass(List.class);
    ArgumentCaptor<List<StaffCreditCardInfo>> updateCaptor = ArgumentCaptor.forClass(List.class);
    verify(insightDao, times(1)).batchInsertStaffCCInfo(captor.capture());
    verify(insightDao, times(1)).batchUpdateStaffCCInfo(updateCaptor.capture());

    List<StaffCreditCardInfo> savedCC = captor.getValue();
    assertIterableEquals(ccInfoToSave, savedCC);

    List<StaffCreditCardInfo> updatedCC = updateCaptor.getValue();
    assertThat(updatedCC, hasSize(1));
    assertThat(ccInfoToUpdate, equalTo(updatedCC.get(0)));
  }
}
