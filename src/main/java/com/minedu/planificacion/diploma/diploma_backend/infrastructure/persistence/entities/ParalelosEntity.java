package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "paralelos", schema = "core")
@Data
public class ParalelosEntity {
    @Id
    @GeneratedValue
    @Column(name = "id", columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "codigo_paralelo", length = 500, nullable = true)
    private String codigoParalelo;

    @Column(name = "nombre_paralelo", length = 500, nullable = true)
    private String nombreParalelo;

    @Column(name = "estado_paralelo", length = 500, nullable = true)
    private String estadoParalelo;

    @Column(name = "descripcion_paralelo", length = 500, nullable = true)
    private String descripcionParalelo;

    @Column(name = "date_create", length = 100, nullable = true)
    private String dateCreate;

    @Column(name = "date_update", length = 100, nullable = true)
    private String dateUpdate;

    @Column(name = "date_delete", length = 100, nullable = true)
    private String dateDelete;

    // @ManyToOne
    // @JoinColumn(name = "id_unidad_educativa", columnDefinition = "uuid", nullable
    // = false)
    // private UnidadesEducativasEntity unidadeseducativas;

}
