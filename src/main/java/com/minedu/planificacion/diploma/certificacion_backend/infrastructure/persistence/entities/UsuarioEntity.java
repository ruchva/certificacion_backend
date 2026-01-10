package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities;

import java.sql.Timestamp;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "usuarios", schema = "usuarios")
@Getter
@Setter
@ToString
@EqualsAndHashCode(of = "id")
public class UsuarioEntity {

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

    @Column(name = "usuario", nullable = false, length = 50)
    private String usuario;

    @Column(name = "contrasena", nullable = false, length = 255)
    private String contrasena;

    @Column(name = "ciudadania_digital", nullable = false)
    private Boolean ciudadaniaDigital;

    @Column(name = "correo_electronico", length = 255)
    private String correoElectronico;

    @Column(name = "intentos", nullable = false)
    private Integer intentos;

    @Column(name = "codigo_desbloqueo", length = 100)
    private String codigoDesbloqueo;

    @Column(name = "codigo_recuperacion", length = 100)
    private String codigoRecuperacion;

    @Column(name = "codigo_transaccion", length = 100)
    private String codigoTransaccion;

    @Column(name = "codigo_activacion", length = 100)
    private String codigoActivacion;

    @Column(name = "fecha_bloqueo")
    private Timestamp fechaBloqueo;

    @Column(name = "url_foto", length = 255)
    private String urlFoto;

    @Column(name = "id_persona", nullable = false)
    private Long idPersona;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_persona", referencedColumnName = "id", insertable = false, updatable = false)
    private PersonaEntity persona;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @ToString.Exclude
    @JsonManagedReference("usuario-roles")
    private Set<UsuarioRolEntity> usuarioRoles;
}
