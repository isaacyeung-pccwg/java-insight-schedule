package com.pccw.schedule.helper;

import com.pccw.schedule.factory.TestReportFactory;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CleanUpJob {

  @Value("${report.files.location}")
  private String reportFileLocation;

  @PostConstruct
  void init() throws IOException {
    Path reportPath = Paths.get(reportFileLocation);
    if (!reportPath.toFile().exists()) {
      Files.createDirectory(reportPath);
    }
  }

  @PreDestroy
  void cleanup() {
    // clean up
    for (File file : TestReportFactory.getReportFiles(reportFileLocation)) {
      file.delete();
    }
  }
}
