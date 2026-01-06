package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "usuarios_roles", schema = "core")
@Data
public class UsuariosRolesEntity {
    @Id
    @GeneratedValue
    @Column(name = "id", columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "date_create", length = 100, nullable = true)
    private String dateCreate;

    @Column(name = "date_update", length = 100, nullable = true)
    private String dateUpdate;

    @Column(name = "date_delete", length = 100, nullable = true)
    private String dateDelete;

    @ManyToOne
    @JoinColumn(name = "id_usuario", columnDefinition = "uuid", nullable = false)
    @JsonBackReference("usuario-roles-core")
    private UsuarioEntity usuarios;

    @ManyToOne
    @JoinColumn(name = "id_rol", columnDefinition = "uuid", nullable = false)
    @JsonBackReference("roles-usuarios-core")
    private RolesEntity roles;
}
