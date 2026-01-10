package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "personas", schema = "usuarios")
@Getter
@Setter
@ToString
@EqualsAndHashCode(of = "id")
public class PersonaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "_estado", nullable = false)
    @Enumerated(EnumType.STRING)
    private EstadoEntity estado;

    @Column(name = "_transaccion", nullable = false)
    private String transaccion;

    @Column(name = "_usuario_creacion", nullable = false)
    private Long usuarioCreacion;

    @Column(name = "_fecha_creacion", nullable = false)
    private Timestamp fechaCreacion;

    @Column(name = "_usuario_modificacion")
    private Long usuarioModificacion;

    @Column(name = "_fecha_modificacion")
    private Timestamp fechaModificacion;

    @Column(name = "nombres", length = 100)
    private String nombres;

    @Column(name = "primer_apellido", length = 100)
    private String primerApellido;

    @Column(name = "segundo_apellido", length = 100)
    private String segundoApellido;

    @Column(name = "tipo_documento", length = 15, nullable = false)
    private String tipoDocumento;

    @Column(name = "tipo_documento_otro", length = 50)
    private String tipoDocumentoOtro;

    @Column(name = "nro_documento", length = 50, nullable = false)
    private String nroDocumento;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "genero", length = 15)
    private String genero;

    @Column(name = "observacion", length = 255)
    private String observacion;

    @Column(name = "uuid_ciudadano", columnDefinition = "uuid")
    private UUID uuidCiudadano;

    @Column(name = "id_departamento")
    private int idDepartamento;

    @Column(name = "id_distrito")
    private int idDistrito;

    @PrePersist
    public void prePersist() {
        if (uuidCiudadano == null) {
            uuidCiudadano = UUID.randomUUID();
        }
    }
}
