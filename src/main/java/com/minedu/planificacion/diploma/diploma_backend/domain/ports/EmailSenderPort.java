package com.minedu.planificacion.diploma.diploma_backend.domain.ports;

public interface EmailSenderPort {
  void send(String to, String subject, String body);

  String loadTemplate(String templateName);
}
