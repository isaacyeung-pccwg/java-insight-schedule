package com.pccw.fileservice.service.impl;

import com.pccw.common.dto.email.EmailRequest;
import com.pccw.common.dto.email.Recipient;
import com.pccw.common.model.Notification;
import com.pccw.common.service.EmailService;
import com.pccw.fileservice.service.NotificationServiceClient;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import javax.mail.Message.RecipientType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class NotificationServiceClientImpl implements NotificationServiceClient {

  private static final Logger log = LoggerFactory.getLogger(NotificationServiceClientImpl.class);

  @Value("${mail.from:insight-noreply-sit@pccwglobal.com}")
  private String from;

  @Value("${mail.to:klaw@pccwglobal.com,jeffreyyu@pccwglobal.com}")
  private String[] recipients;

  private final EmailService emailService;

  private final ITemplateEngine templateEngine;

  @Autowired
  public NotificationServiceClientImpl(EmailService emailService, ITemplateEngine templateEngine) {
    this.emailService = emailService;
    this.templateEngine = templateEngine;
  }

  @Override
  public void sendNotification(Notification notification) {
    log.info("Sending email notification", recipients, notification.toString());
    try {
      Context context = new Context();
      context.setVariable("notification", notification);

      String content = templateEngine.process("sftpConnectionError", context);

      List<Recipient> list = new ArrayList<Recipient>();
      Arrays.stream(recipients)
          .collect(Collectors.toList())
          .forEach(email -> list.add(new Recipient(RecipientType.TO, email)));
      emailService.sendEmail(
          EmailRequest.EmailRequestBuilder.anEmailRequest()
              .withText(content)
              .withSubject(notification.getSubject())
              .withFrom(from)
              .withRecipients(list)
              .build());

      log.info("Sent email notification", list);
    } catch (Exception ex) {
      log.error("Exception sending email notification", ex);
    }
  }
}
