package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "tramite_observaciones", schema = "operativo")
public class TramiteObservacionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "id_tramite", nullable = false)
    private Integer idTramite;

    @Column(name = "id_observacion", nullable = false)
    private Integer idObservacion;

    @Column(name = "descripcion_adicional")
    private String descripcionAdicional;

    @Column(name = "fecha_registro")
    private LocalDateTime fechaRegistro = LocalDateTime.now();

    @Column(name = "usuario_registro")
    private String usuarioRegistro;

    @Column(name = "estado")
    private boolean estado;
}
