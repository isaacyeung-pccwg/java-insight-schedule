package com.pccw.common.dto.email;

import java.util.ArrayList;
import java.util.List;

public class EmailRequest {

  private String subject;
  private String text;
  private String from;
  private List<Recipient> recipients;
  private List<Attachment> attachments;

  public String getSubject() {
    return subject;
  }

  public String getFrom() {
    return from;
  }

  public String getText() {
    return text;
  }

  public List<Recipient> getRecipients() {
    return recipients;
  }

  public List<Attachment> getAttachments() {
    return attachments;
  }

  public static final class EmailRequestBuilder {

    private String subject;
    private String text;
    private String from;
    private List<Recipient> recipients = new ArrayList<>();
    private List<Attachment> attachments = new ArrayList<>();

    private EmailRequestBuilder() {}

    public static EmailRequestBuilder anEmailRequest() {
      return new EmailRequestBuilder();
    }

    public EmailRequestBuilder withSubject(String subject) {
      this.subject = subject;
      return this;
    }

    public EmailRequestBuilder withText(String text) {
      this.text = text;
      return this;
    }

    public EmailRequestBuilder withFrom(String from) {
      this.from = from;
      return this;
    }

    public EmailRequestBuilder withRecipients(List<Recipient> recipients) {
      this.recipients = recipients;
      return this;
    }

    public EmailRequestBuilder withAttachments(List<Attachment> attachments) {
      this.attachments = attachments;
      return this;
    }

    public EmailRequest build() {
      EmailRequest emailRequest = new EmailRequest();
      emailRequest.recipients = this.recipients;
      emailRequest.from = this.from;
      emailRequest.subject = this.subject;
      emailRequest.text = this.text;
      emailRequest.attachments = this.attachments;
      return emailRequest;
    }
  }
}
