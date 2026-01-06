package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities;

import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "derivaciones", schema = "operativo")
@Data
public class DerivacionesEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_derivacion", nullable = false)
    private Integer idDerivacion;

    @Column(name = "id_tramite", nullable = false)
    private Integer idTramite;

    @Column(name = "usuario_origen", nullable = false)
    private Integer usuarioOrigen;

    @Column(name = "usuario_destino", nullable = false)
    private Integer usuarioDestino;

    @Column(name = "fecha_derivacion", nullable = true)
    private Timestamp fechaDerivacion;

    @Column(name = "estado", nullable = false)
    private String estado;

    @Column(name = "observaciones", nullable = true)
    private String observaciones;

    // FOREIGN KEY (id_tramite) REFERENCES operativo.tramites(id_tramite) ON DELETE
    // CASCADE
}
