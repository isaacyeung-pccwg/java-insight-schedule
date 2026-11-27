package com.pccw.schedule;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.pccw.schedule", "com.pccw.common"})
public class InsightScheduleApplication {

  public static void main(String[] args) {
    SpringApplication.run(InsightScheduleApplication.class, args);
  }
}
