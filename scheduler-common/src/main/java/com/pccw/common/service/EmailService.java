package com.pccw.common.service;

import com.pccw.common.dto.email.EmailRequest;
import org.springframework.stereotype.Component;

@Component
public interface EmailService {

  void sendEmail(EmailRequest emailRequest);
}
