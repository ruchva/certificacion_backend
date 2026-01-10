package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities;

import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

@Entity
@Immutable
@Subselect("select * from sie_fdw.vw_datos_estudiantes_6to")
@Data
public class ViewEstudiantesEntity {
  @Id
  @Column(name = "codigo_rude")
  private String codigo_rude;

  @Column(name = "cod_ue_id")
  private Integer cod_ue_id;

  @Column(name = "gestion")
  private Integer gestion;

  @Column(name = "paterno")
  private String paterno;

  @Column(name = "materno")
  private String materno;

  @Column(name = "nombre")
  private String nombre;

  @Column(name = "fecha_nacimiento")
  private Date fecha_nacimiento;

  @Column(name = "genero")
  private String genero;

  @Column(name = "carnet")
  private String carnet;

  @Column(name = "empareja_sereci")
  private Boolean empareja_sereci;

  @Column(name = "expedido_id")
  private Integer expedido_id;

  @Column(name = "dni")
  private Integer dni;

  @Column(name = "paralelo")
  private String paralelo;

  @Column(name = "estado_matricula")
  private String estado_matricula;

  @Column(name = "estado_proceso")
  private String estado_proceso;

  @Column(name = "provincia")
  private String provincia;

  @Column(name = "localidad")
  private String localidad;

  @Column(name = "pais")
  private String pais;

  @Column(name = "nombre_departamento")
  private String nombre_departamento;

  @Column(name = "codigo_departamento")
  private Integer codigo_departamento;

  @Column(name = "nombre_distrito")
  private String nombre_distrito;

  @Column(name = "codigo_distrito")
  private Integer codigo_distrito;
}
