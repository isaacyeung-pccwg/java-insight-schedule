package com.pccw.schedule.controller;

import com.pccw.common.model.ApiError;
import com.pccw.schedule.exception.QuartzException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class ErrorHandlingAdvice extends ResponseEntityExceptionHandler {

  @ExceptionHandler({QuartzException.class})
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  @ResponseBody
  public ApiError handleQuartzException(final QuartzException ex, WebRequest request) {
    logger.error("Error occurred:" + ex.getLocalizedMessage(), ex);
    return new ApiError(ex.getLocalizedMessage(), request.getDescription(false));
  }

  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException ex,
      HttpHeaders headers,
      HttpStatus status,
      WebRequest request) {
    List<String> errors = new ArrayList<String>();
    ex.getBindingResult()
        .getAllErrors()
        .forEach(
            err -> {
              FieldError e = (FieldError) err;
              errors.add(String.format("%s %s", e.getField(), e.getDefaultMessage()));
            });
    ApiError error = new ApiError("invalid input", errors);
    return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler({Exception.class})
  @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
  @ResponseBody
  public ApiError handleAll(final Exception ex, WebRequest request) {
    logger.error("Error occurred:" + ex.getLocalizedMessage(), ex);
    return new ApiError(ex.getLocalizedMessage(), request.getDescription(false));
  }
}
