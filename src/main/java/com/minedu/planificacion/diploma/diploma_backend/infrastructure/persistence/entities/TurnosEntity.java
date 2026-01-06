package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "turnos", schema = "core")
@Data
public class TurnosEntity {
    @Id
    @GeneratedValue
    @Column(name = "id", columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "codigo_turno", unique = true, length = 500, nullable = true)
    private String codigoTurno;

    @Column(name = "nombre_turno", unique = true, length = 500, nullable = true)
    private String nombreTurno;

    @Column(name = "descripcion_turno", length = 500, nullable = true)
    private String descripcionTurno;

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
