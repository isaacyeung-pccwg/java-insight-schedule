package com.pccw.fileservice.service.impl;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.pccw.fileservice.exception.SSHException;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.schmizz.sshj.SSHClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
public class SFTPServiceImplTest {

  @InjectMocks
  private SFTPServiceImpl sftpService;

  @Mock
  private org.springframework.beans.factory.ObjectFactory<SSHClient> sshClientObjectFactory;

  @Mock
  private SSHClient sshClient;

  private int retries;

  @BeforeEach
  void setup() throws IOException {
    retries = 3;
    ReflectionTestUtils.setField(sftpService, "maxRetries", retries);
    when(sshClient.newSFTPClient()).thenThrow(new IOException());
    when(sshClientObjectFactory.getObject()).thenReturn(sshClient);
  }

  @Test
  void uploadFile_returnSSHException_whenReachedMaxRetries() {
    File testFile = new File(".", "text.txt");
    testFile.deleteOnExit();
    List<File> files = new ArrayList<>();
    files.add(testFile);

    SSHException ex =
        assertThrows(
            SSHException.class,
            () -> {
              sftpService.uploadFile(files, "/");
            });
    assertTrue(ex.getMessage().contains(String.format("Retried %d times", retries)));
  }

  @Test
  void downloadFile_returnSSHException_whenReachedMaxRetries() {
    SSHException ex =
        assertThrows(
            SSHException.class,
            () -> {
              sftpService.downloadFile("files", "/");
            });
    assertTrue(ex.getMessage().contains(String.format("Retried %d times", retries)));
  }

  @Test
  void ls_returnSSHException_whenReachedMaxRetries() {
    SSHException ex =
        assertThrows(
            SSHException.class,
            () -> {
              sftpService.ls("/");
            });
    assertTrue(ex.getMessage().contains(String.format("Retried %d times", retries)));
  }
}
