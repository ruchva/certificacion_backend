package com.minedu.planificacion.diploma.certificacion_backend.domain.ports;

public interface EmailSenderPort {
  void send(String to, String subject, String body);

  String loadTemplate(String templateName);
}
