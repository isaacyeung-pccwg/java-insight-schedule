package com.pccw.fileservice.service;

import java.io.File;
import java.util.List;
import net.schmizz.sshj.sftp.RemoteResourceInfo;

public interface SFTPService {

  boolean uploadFile(List<File> files, String remotePath);

  void downloadFile(String remotePath, String localPath);

  List<RemoteResourceInfo> ls(String remotePath);
}
