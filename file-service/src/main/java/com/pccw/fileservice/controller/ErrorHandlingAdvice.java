package com.pccw.fileservice.controller;

import com.pccw.common.exception.DecryptionException;
import com.pccw.common.exception.EncryptionException;
import com.pccw.common.model.ApiError;
import com.pccw.fileservice.exception.FileUploadException;
import com.pccw.fileservice.exception.SSHException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
public class ErrorHandlingAdvice extends ResponseEntityExceptionHandler {

  @ExceptionHandler({EncryptionException.class})
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  @ResponseBody
  public ApiError handleEncryptionException(final EncryptionException ex) {
    logger.error(ex.getLocalizedMessage(), ex);
    return new ApiError(ex.getLocalizedMessage());
  }

  @ExceptionHandler({DecryptionException.class})
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  @ResponseBody
  public ApiError handleDecryptionException(final DecryptionException ex) {
    logger.error(ex.getLocalizedMessage(), ex);
    return new ApiError(ex.getLocalizedMessage());
  }

  @ExceptionHandler({FileUploadException.class})
  public ResponseEntity<Object> handleFileUploadException(
      final FileUploadException ex, WebRequest request) {
    logger.error(ex.getLocalizedMessage(), ex);
    return handleExceptionInternal(
        ex,
        new ApiError(ex.getLocalizedMessage()),
        new HttpHeaders(),
        HttpStatus.INTERNAL_SERVER_ERROR,
        request);
  }

  @ExceptionHandler({SSHException.class})
  public ResponseEntity<Object> handleSSHException(final SSHException ex, WebRequest request) {
    logger.error(ex.getLocalizedMessage(), ex);
    return handleExceptionInternal(
        ex,
        new ApiError(ex.getLocalizedMessage()),
        new HttpHeaders(),
        HttpStatus.INTERNAL_SERVER_ERROR,
        request);
  }

  @ExceptionHandler({Exception.class})
  public ResponseEntity<Object> handleAll(final Exception ex, WebRequest request) {
    logger.error(ex.getLocalizedMessage(), ex);
    final ApiError apiError = new ApiError(ex.getLocalizedMessage(), "Unknown error occurred");
    return handleExceptionInternal(
        ex, apiError, new HttpHeaders(), HttpStatus.INTERNAL_SERVER_ERROR, request);
  }
}
