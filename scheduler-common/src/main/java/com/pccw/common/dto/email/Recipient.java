package com.pccw.common.dto.email;

import javax.mail.Message;

public class Recipient {

  private Message.RecipientType recipientType;
  private String emailAddress;
  private String name;

  public Message.RecipientType getRecipientType() {
    return recipientType;
  }

  public String getEmailAddress() {
    return emailAddress;
  }

  public String getName() {
    return name;
  }

  public Recipient(Message.RecipientType recipientType, String emailAddress) {
    this.recipientType = recipientType;
    this.emailAddress = emailAddress;
  }

  public Recipient(Message.RecipientType recipientType, String emailAddress, String name) {
    this.recipientType = recipientType;
    this.emailAddress = emailAddress;
    this.name = name;
  }
}
