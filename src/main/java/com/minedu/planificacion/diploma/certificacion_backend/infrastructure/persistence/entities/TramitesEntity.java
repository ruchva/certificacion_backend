package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities;

import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "tramites", schema = "operativo") // TODO: Yimi Cambiar schema
@Data
public class TramitesEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tramite")
    private Long id;

    @Column(name = "codigo_rude", nullable = false, length = 20)
    private String codigoRude;
    @Column(name = "estado", nullable = false, length = 10)
    private String estado;
    @Column(name = "fecha_registro", nullable = false)
    private Timestamp fechaRegistro;
    @Column(name = "fecha_limite", nullable = false)
    private Timestamp fechaLimite;
    @Column(name = "observacion", nullable = true)
    private String observacion;
    @Column(name = "id_revisor", nullable = true)
    private Long idRevisor;
    @Column(name = "tipo_tramite", nullable = false, length = 10)
    private String tipoTramite;
    @Column(name = "usuario_registro", nullable = false, length = 50)
    private String usuarioRegistro;
    @Column(name = "fecha_modificacion", nullable = true)
    private Timestamp fechaModificacion;
    @Column(name = "usuario_modificacion", nullable = true, length = 50)
    private String usuarioModificacion;
    @Column(name = "estado_anterior", nullable = false, length = 10)
    private String estadoAnterior;

}
