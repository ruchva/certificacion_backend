package com.minedu.planificacion.diploma.certificacion_backend.application.services.impl;

import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.NotificacionesService;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.NotificacionesEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.NotificacionesRepository;

import java.util.List;

@Service
public class NotificacionesServiceImpl implements NotificacionesService {

  private final NotificacionesRepository repo;

  public NotificacionesServiceImpl(NotificacionesRepository repo) {
    this.repo = repo;
  }

  @Override
  public NotificacionesEntity crearNotificacion(Long usuarioId, String titulo, String mensaje, String tipo) {
    NotificacionesEntity noti = new NotificacionesEntity();
    noti.setUsuarioId(usuarioId);
    noti.setTitulo(titulo);
    noti.setMensaje(mensaje);
    noti.setTipo(tipo);
    // noti.setReferenciaId(referenciaId);
    return repo.save(noti);
  }

  @Override
  public List<NotificacionesEntity> obtenerPorUsuario(Long usuarioId) {
    return repo.findByUsuarioIdOrderByCreatedAtDesc(usuarioId);
  }

  @Override
  public Long contarNoLeidas(Long usuarioId) {
    return repo.countByUsuarioIdAndLeidaFalse(usuarioId);
  }

  @SuppressWarnings("null")
  @Override
  public void marcarComoLeida(Long id) {
    repo.findById(id).ifPresent(n -> {
      n.setLeida(true);
      repo.save(n);
    });
  }
}
