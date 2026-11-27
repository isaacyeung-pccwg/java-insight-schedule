package com.pccw.common.model;

public class SuccesfulResult<T> extends AbstractResult<T> {

  public SuccesfulResult(T result) {
    this.result = result;
  }
}
