package com.pccw.common.service.impl;

import com.pccw.common.dto.email.Attachment;
import com.pccw.common.dto.email.EmailRequest;
import com.pccw.common.dto.email.Recipient;
import com.pccw.common.service.EmailService;
import java.io.IOException;
import java.util.Arrays;
import java.util.stream.Collectors;
import javax.mail.Address;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

  private Logger log = LoggerFactory.getLogger(getClass());

  private final JavaMailSender mailSender;

  @Autowired
  public EmailServiceImpl(JavaMailSender mailSender) {
    this.mailSender = mailSender;
  }

  @Override
  public void sendEmail(EmailRequest emailRequest) {

    if (emailRequest.getRecipients() == null || emailRequest.getRecipients().isEmpty()) {
      return;
    }

    MimeMessage message = mailSender.createMimeMessage();

    try {
      MimeMessageHelper helper = new MimeMessageHelper(message, true);
      helper.setSubject(emailRequest.getSubject());
      helper.setFrom(emailRequest.getFrom());
      for (Recipient recipient : emailRequest.getRecipients()) {
        if (recipient.getRecipientType().equals(Message.RecipientType.TO)) {
          helper.addTo(recipient.getEmailAddress(), recipient.getName());
        } else if (recipient.getRecipientType().equals(Message.RecipientType.CC)) {
          helper.addCc(recipient.getEmailAddress(), recipient.getName());
        } else {
          helper.addBcc(recipient.getEmailAddress(), recipient.getName());
        }
      }
      helper.setText(emailRequest.getText(), true);
      helper.setValidateAddresses(true);
      for (Attachment attachment : emailRequest.getAttachments()) {
        helper.addAttachment(attachment.getFileName(), attachment.getFile());
      }

      log.debug(
          "Sending message to {}",
          Arrays.stream(message.getAllRecipients())
              .map(Address::toString)
              .collect(Collectors.toList()));

      mailSender.send(message);
      log.info(
          "Email '{}' successfully delivered to {} with attachment {}",
          emailRequest.getSubject(),
          emailRequest.getRecipients().stream()
              .map(Recipient::getEmailAddress)
              .collect(Collectors.toSet()),
          emailRequest.getAttachments().stream()
              .map(Attachment::getFileName)
              .collect(Collectors.toSet()));
    } catch (MessagingException | IOException e) {
      log.error("Error occurred while sending email:" + e.getMessage(), e);
    }
  }
}
