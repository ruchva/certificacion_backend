package com.minedu.planificacion.diploma.diploma_backend.application.services;

import com.minedu.planificacion.diploma.diploma_backend.domain.ports.EmailSenderPort;
import org.springframework.stereotype.Service;

@Service
public class UserNotificationService {

  private final EmailSenderPort emailSenderPort;

  public UserNotificationService(EmailSenderPort emailSenderPort) {
    this.emailSenderPort = emailSenderPort;
  }

  public void notifyUser(String email, String message) {
    emailSenderPort.send(email, "Notificación Diploma", message);
  }
}
