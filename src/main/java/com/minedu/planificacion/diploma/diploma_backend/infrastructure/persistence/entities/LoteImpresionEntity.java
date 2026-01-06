package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "lotes_impresion", schema = "operativo")
public class LoteImpresionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_lote")
    private Long idLote;

    @Column(name = "descripcion", nullable = false, length = 200)
    private String descripcion;
    @Column(name = "id_unidad_educativa", nullable = true)
    private Long idUnidadEducativa;
    @Column(name = "id_distrito", nullable = true)
    private Long idDistrito;
    @Column(name = "fecha_registro", nullable = false)
    private LocalDate fechaRegistro;
    @Column(name = "usuario_registro", nullable = false, length = 100)
    private String usuarioRegistro;
    @Column(name = "fecha_impresion", nullable = true)
    private LocalDate fechaImpresion;
    @Column(name = "usuario_impresion", nullable = true, length = 100)
    private String usuarioImpresion;
    @Column(name = "estado", nullable = false)
    private Integer estado;
    @Column(name = "cod_sie_ue", nullable = true)
    private Long codSieUe;
    @Column(name = "id_departamento", nullable = false)
    private Long idDepartamento;
    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    @Column(name = "generado", nullable = false)
    private Integer generado;

    @ManyToOne
    @JoinColumn(name = "id_distrito", referencedColumnName = "id_distrito", insertable = false, updatable = false)
    private ViewDistritos distrito;

}
