package com.pccw.schedule.util;

import static com.pccw.schedule.dto.report.Constants.PURCHASE_CARD_TYPE_FILE_NAME;
import static com.pccw.schedule.dto.report.Constants.TE_CARD_TYPE_FILE_NAME;

import com.pccw.common.exception.BadFileException;
import com.pccw.common.model.AbstractResult;
import com.pccw.common.model.ErrorResult;
import com.pccw.common.model.ExpiredErrorResult;
import com.pccw.common.model.SuccesfulResult;
import com.pccw.common.service.CommonConstant;
import com.pccw.schedule.dto.BAMLCardType;
import com.pccw.schedule.dto.StaffCreditCardInfo;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributeView;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class ImportCCJobUtil {

  public static List<StaffCreditCardInfo> getStaffCreditCardInfo(
      List<AbstractResult<StaffCreditCardInfo>> result) {
    if (result.isEmpty()) {
      return Collections.emptyList();
    }

    return result.stream()
        .filter(x -> x instanceof SuccesfulResult)
        .map(AbstractResult::getResult)
        .collect(Collectors.toList());
  }

  public static List<ErrorResult<StaffCreditCardInfo>> getErrorResult(
      List<AbstractResult<StaffCreditCardInfo>> result) {
    if (result.isEmpty()) {
      return Collections.emptyList();
    }

    return result.stream()
        .filter(x -> x instanceof ErrorResult)
        .map(x -> (ErrorResult<StaffCreditCardInfo>) x)
        .collect(Collectors.toList());
  }

  public static List<SuccesfulResult<StaffCreditCardInfo>> getSuccessResult(
      List<AbstractResult<StaffCreditCardInfo>> result) {
    if (result.isEmpty()) {
      return Collections.emptyList();
    }

    return result.stream()
        .filter(x -> x instanceof SuccesfulResult)
        .map(x -> (SuccesfulResult<StaffCreditCardInfo>) x)
        .collect(Collectors.toList());
  }

  public static List<ExpiredErrorResult<StaffCreditCardInfo>> getExpiredErrorResult(
      List<AbstractResult<StaffCreditCardInfo>> result) {
    if (result.isEmpty()) {
      return Collections.emptyList();
    }

    return result.stream()
        .filter(x -> x instanceof ExpiredErrorResult)
        .map(x -> (ExpiredErrorResult<StaffCreditCardInfo>) x)
        .collect(Collectors.toList());
  }

  public static BAMLCardType getCardTypeByFileName(String fileName) {
    if (fileName.toLowerCase().contains(PURCHASE_CARD_TYPE_FILE_NAME)) {
      return BAMLCardType.PCard;
    } else if (fileName.toLowerCase().contains(TE_CARD_TYPE_FILE_NAME)) {
      return BAMLCardType.TECard;
    } else {
      throw new BadFileException("Invalid File name " + fileName);
    }
  }

  public static LocalDateTime getFileModifiedDateTime(Path filePath) {
    final ZoneId zoneId = ZoneId.of(CommonConstant.TIMEZONE_ID);

    LocalDateTime createdDatetime;
    try {
      createdDatetime =
          Files.getFileAttributeView(filePath, BasicFileAttributeView.class)
              .readAttributes()
              .lastModifiedTime()
              .toInstant()
              .atZone(zoneId)
              .toLocalDateTime();
    } catch (IOException e) {
      createdDatetime =
          Instant.ofEpochMilli(filePath.toFile().lastModified()).atZone(zoneId).toLocalDateTime();
    }

    return createdDatetime;
  }
}
