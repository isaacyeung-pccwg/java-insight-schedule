package com.pccw.common.model;

import java.util.ArrayList;
import java.util.List;

public class ExpiredErrorResult<T> extends AbstractResult<T> {

  private List<String> messages = new ArrayList<>();

  public ExpiredErrorResult(T result) {
    this.result = result;
  }

  public ExpiredErrorResult(T result, List<String> messages) {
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
