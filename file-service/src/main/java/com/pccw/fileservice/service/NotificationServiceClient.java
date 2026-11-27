package com.pccw.fileservice.service;

import com.pccw.common.model.Notification;

public interface NotificationServiceClient {

  /**
   * Send notification out
   *
   * @param notification The Notification to be sent
   */
  void sendNotification(Notification notification);
}
