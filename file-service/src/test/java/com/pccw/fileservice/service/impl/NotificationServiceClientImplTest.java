package com.pccw.fileservice.service.impl;

import static org.mockito.ArgumentMatchers.anyObject;
import static org.mockito.Mockito.verify;
import static org.mockito.internal.verification.VerificationModeFactory.times;

import com.pccw.common.model.Notification;
import com.pccw.common.service.EmailService;
import com.pccw.common.utils.StringUtils;
import java.time.ZonedDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.thymeleaf.ITemplateEngine;

@ExtendWith(MockitoExtension.class)
class NotificationServiceClientImplTest {

  @Mock
  EmailService emailService;
  @Mock
  ITemplateEngine templateEngine;

  private NotificationServiceClientImpl serviceClient;

  @BeforeEach
  void setup() {
    serviceClient = new NotificationServiceClientImpl(emailService, templateEngine);
    ReflectionTestUtils.setField(serviceClient, "from", "");
    ReflectionTestUtils.setField(serviceClient, "recipients", new String[]{"test@pccwglobal.com"});
  }

  @Test
  void sendNotification() {
    Notification notification = new Notification();
    notification.setJobName("job name");
    notification.setContent(
        StringUtils.getStackTraceFromException(new Exception("test exception")));
    notification.setTimestamp(ZonedDateTime.now());

    NotificationServiceClientImpl client = Mockito.spy(serviceClient);

    client.sendNotification(notification);

    verify(emailService, times(1)).sendEmail(anyObject());
  }
}
