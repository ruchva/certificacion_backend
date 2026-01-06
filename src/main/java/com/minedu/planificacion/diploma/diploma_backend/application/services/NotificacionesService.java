package com.minedu.planificacion.diploma.diploma_backend.application.services;

import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.NotificacionesEntity;

import java.util.List;

public interface NotificacionesService {

  NotificacionesEntity crearNotificacion(Long usuarioId, String titulo, String mensaje, String tipo);

  List<NotificacionesEntity> obtenerPorUsuario(Long usuarioId);

  Long contarNoLeidas(Long usuarioId);

  void marcarComoLeida(Long id);
}
