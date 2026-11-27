package com.pccw.schedule.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MaskUtil {

  public static String mask(
      final String content,
      final int displayDigits,
      final String maskingChar,
      boolean maskFromBeginning) {

    if (displayDigits <= 0) {
      throw new IllegalArgumentException("Display digit need to be greater than zero!");
    }

    if (content == null || content.isEmpty()) {
      return "";
    }

    String message = maskFromBeginning ? content : new StringBuilder(content).reverse().toString();
    Matcher matcher = Pattern.compile("[a-zA-Z0-9]+").matcher(message);
    StringBuilder finalMask = new StringBuilder();

    while (matcher.find()) {
      String group = matcher.group();
      int groupLength = group.length();

      if (groupLength > displayDigits) {
        for (int i = 0; i < (group.length() - displayDigits); i++) {
          finalMask.append(maskingChar);
        }
        finalMask.append(group.substring(groupLength - displayDigits));
      }
      if (finalMask.length() > 0) {
        message = message.replace(group, finalMask);
      }
    }
    return maskFromBeginning ? message : new StringBuilder(message).reverse().toString();
  }
}
