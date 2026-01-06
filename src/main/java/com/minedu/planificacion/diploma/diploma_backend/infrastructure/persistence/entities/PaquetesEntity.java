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
@Table(name = "paquetes", schema = "operativo")
@Data
public class PaquetesEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paquete", nullable = false)
    private Integer idPaquete;

    @Column(name = "usuario_creacion", nullable = false)
    private Integer usuarioCreacion;

    @Column(name = "fecha_creacion", nullable = false)
    private Timestamp fechaCreacion;

    @Column(name = "etiqueta_contenido", nullable = true)
    private String etiquetaContenido;

    @Column(name = "estado", nullable = false)
    private String estado;

    // FOREIGN KEY (id_tramite) REFERENCES operativo.tramites(id_tramite) ON DELETE
    // CASCADE
    // FOREIGN KEY (id_usuario) REFERENCES operativo.usuarios(id_usuario) ON DELETE
    // CASCADE
}
