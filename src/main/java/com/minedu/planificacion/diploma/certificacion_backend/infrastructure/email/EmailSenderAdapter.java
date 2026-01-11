package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import com.minedu.planificacion.diploma.certificacion_backend.domain.ports.EmailSenderPort;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Component
public class EmailSenderAdapter implements EmailSenderPort {

  private static final Logger log = LoggerFactory.getLogger(EmailSenderAdapter.class);
  private final JavaMailSender mailSender;

  public EmailSenderAdapter(JavaMailSender mailSender) {
    this.mailSender = mailSender;
  }

  /**
   * Envío de correo electrónico en formato HTML de manera asíncrona.
   */
  @SuppressWarnings("null")
  @Override
  @Async
  public void send(String to, String subject, String body) {
    try {
      log.info("📧 Enviando correo async a {}", to);

      MimeMessage message = mailSender.createMimeMessage();
      MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

      helper.setTo(to);
      helper.setSubject(subject);
      helper.setText(body, true);

      mailSender.send(message);

      log.info("Correo enviado correctamente a {}", to);
    } catch (MessagingException e) {
      log.error("Error enviando correo a {}", to, e);
      throw new RuntimeException("Error enviando correo a " + to, e);
    }
  }

  /**
   * Plantilla HTML desde resources/templates de forma segura.
   */
  @Override
  public String loadTemplate(String templateName) {
    ClassPathResource resource = new ClassPathResource("templates/" + templateName);
    try (InputStream inputStream = resource.getInputStream()) {
      return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      log.error("Error cargando plantilla: {}", templateName, e);
      throw new RuntimeException("Error cargando plantilla: " + templateName, e);
    }
  }
}
