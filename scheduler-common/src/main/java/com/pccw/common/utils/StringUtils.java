package com.pccw.common.utils;

import java.io.PrintWriter;
import java.io.StringWriter;

public class StringUtils {

  public static String getStackTraceFromException(Throwable ex) {
    StringWriter sw = new StringWriter();
    PrintWriter pw = new PrintWriter(sw);
    ex.printStackTrace(pw);
    return sw.toString();
  }
}
