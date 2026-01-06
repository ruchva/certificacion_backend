package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "roles", schema = "core")
@Data
public class RolesEntity {
    @Id
    @GeneratedValue
    @Column(name = "id", columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "codigo_rol", unique = true, length = 500, nullable = true)
    private String codigoRol;

    @Column(name = "nombre_rol", unique = true, length = 500, nullable = true)
    private String nombreRol;

    @Column(name = "estado_rol", length = 500, nullable = true)
    private String estadoRol;

    @Column(name = "descripcion_rol", length = 500, nullable = true)
    private String descripcionRol;

    @Column(name = "date_create", length = 100, nullable = true)
    private String dateCreate;

    @Column(name = "date_update", length = 100, nullable = true)
    private String dateUpdate;

    @Column(name = "date_delete", length = 100, nullable = true)
    private String dateDelete;

    @OneToMany(mappedBy = "roles", cascade = CascadeType.ALL)
    @JsonManagedReference("roles-usuarios-core")
    private List<UsuariosRolesEntity> idUsuariosRoles;
}
