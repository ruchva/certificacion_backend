package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "bitacora", schema = "core")
@Data
public class BitacoraEntity {
    @Id
    @GeneratedValue
    @Column(name = "id", columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "codigo_bitacora", unique = true, length = 500, nullable = true)
    private String codigoBitacora;

    @Column(name = "dato_bitacora", unique = true, length = 500, nullable = true)
    private String datoBitacora;

    @Column(name = "accion_bitacora", unique = true, length = 500, nullable = true)
    private String accionBitacora;

    @Column(name = "valor_bitacora", unique = true, length = 500, nullable = true)
    private String valorBitacora;

    @Column(name = "name_tabla_bitacora", unique = true, length = 500, nullable = true)
    private String nameTablaBitacora;

    @Column(name = "estado_bitacora", length = 500, nullable = true)
    private String estadoBitacora;

    @Column(name = "descripcion_bitacora", length = 500, nullable = true)
    private String descripcionBitacora;

    @Column(name = "date_create", length = 100, nullable = true)
    private String dateCreate;

    @Column(name = "date_update", length = 100, nullable = true)
    private String dateUpdate;

    @Column(name = "date_delete", length = 100, nullable = true)
    private String dateDelete;
}
