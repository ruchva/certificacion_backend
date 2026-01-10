package com.minedu.planificacion.diploma.certificacion_backend.application.services;

import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.certificacion_backend.domain.ports.EmailSenderPort;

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
