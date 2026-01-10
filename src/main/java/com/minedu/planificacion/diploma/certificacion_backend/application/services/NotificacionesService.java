package com.minedu.planificacion.diploma.certificacion_backend.application.services;

import java.util.List;

import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.NotificacionesEntity;

public interface NotificacionesService {

  NotificacionesEntity crearNotificacion(Long usuarioId, String titulo, String mensaje, String tipo);

  List<NotificacionesEntity> obtenerPorUsuario(Long usuarioId);

  Long contarNoLeidas(Long usuarioId);

  void marcarComoLeida(Long id);
}
