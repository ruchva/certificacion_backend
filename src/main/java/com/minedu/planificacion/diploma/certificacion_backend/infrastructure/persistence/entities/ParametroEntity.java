package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities;

import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "parametros", schema = "parametricas")
@Getter
@Setter
@ToString
@EqualsAndHashCode(of = "id")
public class ParametroEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "_estado", nullable = false)
    @Enumerated(EnumType.STRING) // mapea el String 'ACTIVO'/'INACTIVO' a un enum
    private EstadoEntity estado; // enum Estado

    private String _transaccion;
    private Long _usuario_creacion;
    private Timestamp _fecha_creacion;
    private Long _usuario_modificacion;
    private Timestamp _fecha_modificacion;
    private String codigo;
    private String nombre;
    private String grupo;
    private String descripcion;

}
