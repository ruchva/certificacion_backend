package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities;

import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.base.AuditoriaBaseEntity;

import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad Notificaciones con auditoría.
 * Equals y HashCode solo dependen del ID para seguridad con JPA.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false, onlyExplicitlyIncluded = true)
@ToString(callSuper = true)
@Entity
@Table(name = "notificaciones", schema = "operativo")
public class NotificacionesEntity extends AuditoriaBaseEntity {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @EqualsAndHashCode.Include
  private Long id;

  @Column(name = "usuario_id", nullable = false)
  private Long usuarioId;

  @Column(name = "titulo", nullable = false, length = 255)
  private String titulo;

  @Column(name = "mensaje", nullable = false, columnDefinition = "TEXT")
  private String mensaje;

  @Column(name = "leida", nullable = false)
  private Boolean leida = false;

  @Column(name = "tipo", length = 100)
  private String tipo;
}
