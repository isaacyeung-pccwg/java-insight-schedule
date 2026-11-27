package com.pccw.fileservice.service.impl;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.pccw.common.service.CommonConstant;
import com.pccw.common.service.cryptography.EncryptionService;
import com.pccw.common.service.cryptography.impl.EncryptionServiceImpl;
import com.pccw.fileservice.service.SFTPService;
import java.io.File;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Objects;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.util.ReflectionUtils;

@ExtendWith(MockitoExtension.class)
class BAMLServiceImplTest {

  @InjectMocks
  private BAMLServiceImpl bamlService;

  @Mock
  private SFTPService sftpService;

  private EncryptionService encryptionService;

  private File reportDir;

  private String key;

  @BeforeEach
  void setUp() {
    Field field = ReflectionUtils.findField(BAMLServiceImpl.class, "reportFileLocation");
    ReflectionUtils.makeAccessible(field);
    String reportFileLocation = ".";
    ReflectionUtils.setField(field, bamlService, reportFileLocation);

    key = RandomStringUtils.randomAlphanumeric(16);
    Field encKeyField = ReflectionUtils.findField(BAMLServiceImpl.class, "encryptionKey");
    ReflectionUtils.makeAccessible(encKeyField);
    ReflectionUtils.setField(encKeyField, bamlService, key);

    reportDir = new File(reportFileLocation);
    reportDir.mkdirs();

    encryptionService = new EncryptionServiceImpl();
  }

  @Test
  void uploadReportsToBAML() throws Exception {

    when(sftpService.uploadFile(any(), any())).thenReturn(true);

    File testFile = new File(reportDir, "text.txt");
    testFile.deleteOnExit();

    PrintWriter writer = new PrintWriter(testFile, "UTF-8");
    writer.println("test");
    writer.flush();
    writer.close();

    encryptionService.encryptFile(testFile, key);

    bamlService.uploadReportsToBAML();

    ArgumentCaptor<List<File>> captor = ArgumentCaptor.forClass(List.class);
    verify(sftpService, times(1)).uploadFile(captor.capture(), any());

    assertAll(
        "",
        () ->
            assertThat(
                Objects.requireNonNull(
                    reportDir.list(
                        (dir, name) -> name.endsWith(CommonConstant.ENCRYPTED_FILE_SUFFIX)))
                    .length,
                equalTo(0)),
        () -> assertThat(captor.getValue(), hasSize(1)),
        () -> assertThat(captor.getValue().get(0).getName(), equalTo("text.txt")));
  }

  @Test
  void uploadReportsToBAML_noData() {
    bamlService.uploadReportsToBAML();

    ArgumentCaptor<List<File>> captor = ArgumentCaptor.forClass(List.class);
    verify(sftpService, times(1)).uploadFile(captor.capture(), any());

    assertAll(
        "",
        () ->
            assertThat(
                Objects.requireNonNull(
                    reportDir.list(
                        (dir, name) -> name.endsWith(CommonConstant.ENCRYPTED_FILE_SUFFIX)))
                    .length,
                equalTo(0)),
        () -> assertThat(captor.getValue(), hasSize(0)));
  }
}
