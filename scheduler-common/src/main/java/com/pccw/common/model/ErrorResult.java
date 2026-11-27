package com.pccw.common.model;

import java.util.ArrayList;
import java.util.List;

public class ErrorResult<T> extends AbstractResult<T> {

  private List<String> messages = new ArrayList<>();

  public ErrorResult(T result) {
    this.result = result;
  }

  public ErrorResult(T result, List<String> messages) {
    this.messages = messages;
    this.result = result;
  }

  public List<String> getMessages() {
    return messages;
  }

  public void addMessage(String message) {
    messages.add(message);
  }
}
