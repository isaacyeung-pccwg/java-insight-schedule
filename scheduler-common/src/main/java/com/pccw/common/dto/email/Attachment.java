package com.pccw.common.dto.email;

import java.io.File;

public class Attachment {

  private String fileName;
  private File file;

  public String getFileName() {
    return fileName;
  }

  public File getFile() {
    return file;
  }

  public Attachment(String fileName, File file) {
    this.fileName = fileName;
    this.file = file;
  }
}
