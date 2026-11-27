package com.pccw.common.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Collections;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ApiError {

  private String message;
  private List<String> errors;

  public String getMessage() {
    return message;
  }

  public List<String> getErrors() {
    return errors;
  }

  public ApiError(String message) {
    this.message = message;
  }

  public ApiError(String message, List<String> errors) {
    this.message = message;
    this.errors = errors;
  }

  public ApiError(String message, String error) {
    this.message = message;
    errors = Collections.singletonList(error);
  }
}
