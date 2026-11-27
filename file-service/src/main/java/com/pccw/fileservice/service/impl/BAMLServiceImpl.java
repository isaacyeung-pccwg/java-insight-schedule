package com.pccw.fileservice.service.impl;

import com.pccw.common.model.Notification;
import com.pccw.common.service.CommonConstant;
import com.pccw.common.service.cryptography.DecryptionService;
import com.pccw.common.service.cryptography.impl.DecryptionServiceImpl;
import com.pccw.common.utils.StringUtils;
import com.pccw.fileservice.exception.FileUploadException;
import com.pccw.fileservice.service.BAMLService;
import com.pccw.fileservice.service.NotificationServiceClient;
import com.pccw.fileservice.service.SFTPService;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class BAMLServiceImpl implements BAMLService {

  private Logger log = LoggerFactory.getLogger(getClass());

  @Value("${report.files.location}")
  private String reportFileLocation;

  @Value("${baml.server.remote.path}")
  private String remotePath;

  @Value("${baml.server.remote.download.path}")
  private String remoteDownloadPath;

  @Value("${report.files.encrypt.key}")
  private String encryptionKey;

  @Value("${baml.download.job.name}")
  private String downloadJobName;

  @Value("${baml.upload.job.name}")
  private String uploadJobName;

  @Value("${baml.host}")
  private String host;

  @Value("${baml.username}")
  private String username;

  private final SFTPService sftpService;

  private final DecryptionService decryptionService = new DecryptionServiceImpl();

  private final NotificationServiceClient notificationService;

  @Autowired
  public BAMLServiceImpl(SFTPService sftpService, NotificationServiceClient notificationService) {
    this.sftpService = sftpService;
    this.notificationService = notificationService;
  }

  @Override
  public List<String> uploadReportsToBAML() {
    log.debug("start uploading reports to BAML server..");

    Path encryptedFileLocation = Paths.get(reportFileLocation);

    List<File> encryptedFiles = new ArrayList<>();
    List<File> decryptedFiles = new ArrayList<>();
    boolean success = false;

    try (Stream<Path> fileStream = Files.list(encryptedFileLocation)) {
      encryptedFiles =
          fileStream
              .filter(
                  x ->
                      x.toFile().isFile()
                          && x.toFile().getName().endsWith(CommonConstant.ENCRYPTED_FILE_SUFFIX))
              .map(Path::toFile)
              .collect(Collectors.toList());

      decryptedFiles =
          encryptedFiles.stream()
              .map(x -> decryptionService.decryptFile(x, encryptionKey))
              .collect(Collectors.toList());

      success = sftpService.uploadFile(decryptedFiles, remotePath);

      return decryptedFiles.stream().map(File::getName).collect(Collectors.toList());
    } catch (Exception e) {
      sendNotificationOnException(uploadJobName, e);
      throw new FileUploadException(
          "Error occurred while uploading file to BAML:" + e.getMessage(), e);
    } finally {
      // clean up
      if (success) {
        log.debug("All files uploaded to BAML, start cleaning up...");
        encryptedFiles.forEach(FileUtils::deleteQuietly);
        decryptedFiles.forEach(FileUtils::deleteQuietly);

        log.debug("{} Files are deleted successfully", encryptedFiles.size());
      } else {
        log.debug("There is no file to be uploaded in directory {}", encryptedFileLocation);
      }
    }
  }

  @Override
  public void downloadCSVFromBAML() {
    log.debug("start downloading card holder information csv files..");
    try {
      sftpService.downloadFile(remoteDownloadPath, reportFileLocation);
    } catch (Exception ex) {
      sendNotificationOnException(downloadJobName, ex);
    }
  }

  private void sendNotificationOnException(String jobName, Throwable ex) {
    Notification notification = new Notification();
    notification.setJobName(jobName);
    notification.setHostname(host);
    notification.setUsername(username);
    notification.setMessage(ex.getMessage());
    notification.setContent(StringUtils.getStackTraceFromException(ex));
    notification.setTimestamp(ZonedDateTime.now());
    notificationService.sendNotification(notification);
  }
}
