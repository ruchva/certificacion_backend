package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "estudiantes_estados_matriculas", schema = "core")
@Data
public class EstudiantesEstadosMatriculasEntity {
    @Id
    @GeneratedValue
    @Column(name = "id", columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "codigo_matricula", unique = true, length = 500, nullable = true)
    private String codigoMatricula;

    @Column(name = "nombre_matricula", unique = true, length = 500, nullable = true)
    private String nombreMatricula;

    @Column(name = "descripcion_matricula", unique = true, length = 500, nullable = true)
    private String descripcionMatricula;

    @Column(name = "date_create", length = 100, nullable = true)
    private String dateCreate;

    @Column(name = "date_update", length = 100, nullable = true)
    private String dateUpdate;

    @Column(name = "date_delete", length = 100, nullable = true)
    private String dateDelete;


}
