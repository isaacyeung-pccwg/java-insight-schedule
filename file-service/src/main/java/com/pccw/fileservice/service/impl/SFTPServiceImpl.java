package com.pccw.fileservice.service.impl;

import com.pccw.fileservice.exception.SSHException;
import com.pccw.fileservice.service.SFTPService;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import net.schmizz.sshj.SSHClient;
import net.schmizz.sshj.sftp.RemoteResourceInfo;
import net.schmizz.sshj.sftp.SFTPClient;
import net.schmizz.sshj.xfer.FileSystemFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SFTPServiceImpl implements SFTPService {

  public static final String IMPORT_CC_CARDHOLDER_INFO_REPORT_EMAIL_SUBJECT =
      "BAML Cardholder Import - Summary Report";

  private Logger log = LoggerFactory.getLogger(getClass());

  @Value("${baml.host}")
  private String host;

  @Value("${baml.username}")
  private String username;

  @Value("${baml.password}")
  private String password;

  @Value("${baml.max.retries:3}")
  private int maxRetries;

  private final ObjectFactory<SSHClient> sshClientObjectFactory;

  @Autowired
  public SFTPServiceImpl(
      ObjectFactory<SSHClient> sshClientObjectFactory) {
    this.sshClientObjectFactory = sshClientObjectFactory;
  }

  @Override
  public boolean uploadFile(List<File> files, String remotePath) {
    boolean success = false;
    int failures = -1;

    if (!files.isEmpty()) {
      try (SSHClient sshClient = sshClientObjectFactory.getObject()) {
        while (!success && failures < maxRetries) {
          try {
            SFTPClient sftpClient = sshClient.newSFTPClient();
            if (sftpClient != null) {
              sftpClient.getFileTransfer().setPreserveAttributes(false);

              for (File file : files) {
                sftpClient.put(new FileSystemFile(file), remotePath);
                log.info("File {} uploaded successfully to {}", file, host);
              }

              success = true;
            }
          } catch (IOException e) {
            failures++;
            if (failures >= maxRetries) {
              throw e;
            }
          }
        }
      } catch (IOException e) {
        String msg =
            String.format(
                "Error occurred while connecting to %s : %s. Retried %d times.",
                sshClientObjectFactory.getObject().getRemoteHostname(), e.getMessage(), maxRetries);
        SSHException ex = new SSHException(msg, e);
        log.error(msg, ex);
        throw ex;
      }
    }

    return success;
  }

  @Override
  public void downloadFile(String remotePath, String localPath) {
    boolean success = false;
    int failures = -1;

    try (SSHClient sshClient = sshClientObjectFactory.getObject()) {
      while (!success && failures < maxRetries) {
        try {
          SFTPClient sftpClient = sshClient.newSFTPClient();
          if (sftpClient != null) {
            List<RemoteResourceInfo> remoteFiles =
                sftpClient.ls(
                    remotePath,
                    //resource -> resource.isRegularFile() 
                  resource -> !resource.isDirectory()
                  && resource.getName().toLowerCase().endsWith(".csv"));
            log.debug(
                "Start downloading file {}",
                remoteFiles.stream().map(RemoteResourceInfo::getName).collect(Collectors.toList()));
            for (RemoteResourceInfo remoteFile : remoteFiles) {
              File targetFile = new File(localPath, remoteFile.getName());
              sftpClient.get(remoteFile.getPath(), new FileSystemFile(targetFile));
              log.debug("Remote file {} downloaded to {}", remoteFile.getPath(), targetFile.getAbsolutePath());
              //sftpClient.get(remoteFile.getPath(), localPath);
              //log.debug("Remote file {} downloaded to {}", remoteFile.getPath(), localPath);
            }
            success = true;
          }
        } catch (IOException e) {
          failures++;
          log.warn("SFTP download attempt {}/{} failed: {}", failures + 1, maxRetries + 1, e.getMessage(), e);
          if (failures >= maxRetries) {
            throw e;
          }
        }
      }
    } catch (IOException e) {
      String msg =
          String.format(
              "Error occurred while connecting to %s : %s. Retried %d times.",
              sshClientObjectFactory.getObject().getRemoteHostname(), e.getMessage(), maxRetries);
      SSHException ex = new SSHException(msg, e);
      log.error(msg, ex);
      throw ex;
    }
  }

  @Override
  public List<RemoteResourceInfo> ls(String remotePath) {
    int failures = -1;

    try (SSHClient sshClient = sshClientObjectFactory.getObject()) {
      while (failures < maxRetries) {
        try {
          SFTPClient sftpClient = sshClient.newSFTPClient();
          List<RemoteResourceInfo> remoteResourceInfos = sftpClient.ls(remotePath);
          remoteResourceInfos.forEach(
              remoteResourceInfo -> {
                if (remoteResourceInfo.isRegularFile()) {
                  log.debug(
                      "Remote file {} at {}",
                      remoteResourceInfo.getName(),
                      remoteResourceInfo.getPath());
                }
              });

          return remoteResourceInfos;
        } catch (IOException e) {
          failures++;
          if (failures >= maxRetries) {
            throw e;
          }
        }
      }
    } catch (IOException e) {
      String msg =
          String.format(
              "Error occurred while connecting to %s : %s. Retried %d times.",
              sshClientObjectFactory.getObject().getRemoteHostname(), e.getMessage(), maxRetries);
      SSHException ex = new SSHException(msg, e);
      log.error(msg, ex);
      throw ex;
    }
    return null;
  }
}
