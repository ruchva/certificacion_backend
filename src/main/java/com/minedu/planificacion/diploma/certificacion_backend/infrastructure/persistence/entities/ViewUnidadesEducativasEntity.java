package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities;

import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Immutable
@Subselect("select * from sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to")
@Data
public class ViewUnidadesEducativasEntity {
    @Id
    @Column(name = "cod_ue_id")
    private Integer cod_ue_id;

    @Column(name = "desc_ue")
    private String desc_ue;

    @Column(name = "direccion")
    private String direccion;

    @Column(name = "cod_distrito")
    private Integer cod_distrito;

    @Column(name = "id_departamento")
    private Integer id_departamento;

    @Column(name = "departamento_abreviacion")
    private String departamento_abreviacion;

    @Column(name = "nombre_departamento")
    private String nombre_departamento;

    @Column(name = "usuario_id")
    private Integer usuario_id;

    @Column(name = "persona_id")
    private Integer persona_id;

    @Column(name = "director_correo")
    private String director_correo;

    @Column(name = "director_nombre")
    private String director_nombre;

    @Column(name = "director_primer_apellido")
    private String director_primer_apellido;

    @Column(name = "director_segundo_apellido")
    private String director_segundo_apellido;

    @Column(name = "cantidad_paralelos")
    private Integer cantidad_paralelos;

    @Column(name = "gestion")
    private Integer gestion;

    @Column(name = "total_estudiantes_6to")
    private Long total_estudiantes_6to;
}
