package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.NotificacionesEntity;

@Repository
public interface NotificacionesRepository extends JpaRepository<NotificacionesEntity, Long> {

  // Obtener todas las notificaciones de un usuario descendente

  List<NotificacionesEntity> findByUsuarioIdOrderByCreatedAtDesc(Long usuarioId);

  // Contar cuántas notificaciones no leídas tiene un usuario
  Long countByUsuarioIdAndLeidaFalse(Long usuarioId);
}
