package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "paquete_documentos", schema = "operativo")
@Data
public class PaqueteDocumentosEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paquete_documento", nullable = false)
    private Integer idPaqueteDocumento;

    @Column(name = "id_paquete", nullable = false)
    private Integer idPaquete;

    @Column(name = "id_derivacion", nullable = false)
    private Integer idDerivacion;

    @Column(name = "id_documento", nullable = true)
    private Integer idDocumento;

    @Column(name = "id_diploma", nullable = true)
    private Integer idDiploma;

    // CONSTRAINT fk_derivacion FOREIGN KEY (id_derivacion) REFERENCES
    // operativo.derivaciones(id_derivacion) ON DELETE CASCADE,
    // CONSTRAINT fk_paquete FOREIGN KEY (id_paquete) REFERENCES
    // operativo.paquetes(id_paquete) ON DELETE CASCADE

}
