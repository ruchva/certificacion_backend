package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "tramites", schema = "operativo")
@Data
public class TramiteEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tramite")
    private Integer idTramite;

    @Column(name = "codigo_rude", nullable = false, length = 18)
    private String codigoRude;

    @Column(name = "estado", nullable = false, columnDefinition = "varchar(50)")
    private String estado;

    @Column(name = "fecha_registro")
    private LocalDate fechaRegistro;

    @Column(name = "fecha_limite")
    private LocalDate fechaLimite;

    @Column(name = "observacion")
    private Integer observacion;

    @Column(name = "id_revisor")
    private Integer idRevisor;

    @Column(name = "tipo_tramite", length = 10)
    private String tipoTramite;

    @Column(name = "usuario_registro", length = 100)
    private String usuarioRegistro;

    @Column(name = "fecha_modificacion")
    private LocalDate fechaModificacion;

    @Column(name = "usuario_modificacion", length = 100)
    private String usuarioModificacion;
}
