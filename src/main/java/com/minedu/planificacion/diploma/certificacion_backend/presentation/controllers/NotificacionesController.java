package com.minedu.planificacion.diploma.certificacion_backend.presentation.controllers;

import org.springframework.web.bind.annotation.*;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.NotificacionesService;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.NotificacionesEntity;

import java.util.List;

@RestController
@RequestMapping("/api/notificaciones")
public class NotificacionesController {

  private final NotificacionesService service;

  public NotificacionesController(NotificacionesService service) {
    this.service = service;
  }

  // Obtener todas las notificaciones de un usuario
  @GetMapping("/{usuarioId}")
  public List<NotificacionesEntity> obtenerPorUsuario(@PathVariable Long usuarioId) {
    return service.obtenerPorUsuario(usuarioId);
  }

  // Contar no leídas
  @GetMapping("/{usuarioId}/count")
  public Long contarNoLeidas(@PathVariable Long usuarioId) {
    return service.contarNoLeidas(usuarioId);
  }

  // Marcar una notificación como leída
  @PutMapping("/{id}/leer")
  public void marcarComoLeida(@PathVariable Long id) {
    service.marcarComoLeida(id);
  }

  // Crear notificación manual (opcional)
  @PostMapping
  public NotificacionesEntity crear(@RequestBody NotificacionesEntity notificacion) {
    return service.crearNotificacion(
        notificacion.getUsuarioId(),
        notificacion.getTitulo(),
        notificacion.getMensaje(),
        notificacion.getTipo());
  }
}
