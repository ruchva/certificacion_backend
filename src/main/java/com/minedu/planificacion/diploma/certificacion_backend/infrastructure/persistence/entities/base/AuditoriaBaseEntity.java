package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.base;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.LastModifiedBy;

import java.util.Date;

@MappedSuperclass
@Getter
@Setter
public abstract class AuditoriaBaseEntity {

  @CreatedBy
  @Column(name = "user_created")
  private Long userCreated;

  @LastModifiedBy
  @Column(name = "user_updated")
  private Long userUpdated;

  @Column(name = "user_deleted")
  private Long userDeleted;

  @CreationTimestamp
  @Temporal(TemporalType.TIMESTAMP)
  @Column(name = "created_at", updatable = false)
  private Date createdAt;

  @UpdateTimestamp
  @Temporal(TemporalType.TIMESTAMP)
  @Column(name = "updated_at")
  private Date updatedAt;

  @Column(name = "deleted_at")
  @Temporal(TemporalType.TIMESTAMP)
  private Date deletedAt;
}
