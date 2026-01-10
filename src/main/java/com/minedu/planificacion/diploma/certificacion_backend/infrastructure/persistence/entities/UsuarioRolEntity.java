package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities;

import java.sql.Timestamp;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "usuarios_roles", schema = "usuarios")
@Getter
@Setter
@ToString
@EqualsAndHashCode(of = "id")
public class UsuarioRolEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "_estado", nullable = false)
    @Enumerated(EnumType.STRING)
    private EstadoEntity estado;

    @Column(name = "_transaccion", nullable = false)
    private String transaccion;

    @Column(name = "_usuario_creacion", nullable = false)
    private Long usuarioCreacion;

    @Column(name = "_fecha_creacion", nullable = false)
    private Timestamp fechaCreacion;

    @Column(name = "_usuario_modificacion")
    private Long usuarioModificacion;

    @Column(name = "_fecha_modificacion")
    private Timestamp fechaModificacion;

    @Column(name = "id_rol", nullable = false)
    private Long idRol;

    @Column(name = "id_usuario", nullable = false)
    private Long idUsuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_rol", referencedColumnName = "id", insertable = false, updatable = false)
    @JsonBackReference("rol-usuarios")
    private RolEntity rol;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", referencedColumnName = "id", insertable = false, updatable = false)
    @JsonBackReference("usuario-roles")
    private UsuarioEntity usuario;
}
