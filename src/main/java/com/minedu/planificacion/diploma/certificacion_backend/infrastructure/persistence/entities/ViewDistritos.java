package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities;

import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Entity
@Immutable
@Subselect("select * from sie_fdw.vw_distritos")
@Data
public class ViewDistritos {
    @Id
    @Column(name = "id_distrito")
    private Integer idDistrito;

    @Column(name = "nombre_distrito")
    private String nombreDistrito;

    @Column(name = "id_departamento")
    private Integer idDepartamento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_departamento", referencedColumnName = "id_departamento", insertable = false, updatable = false)
    @JsonIgnore
    private DepartamentosEntity departamento;
}
