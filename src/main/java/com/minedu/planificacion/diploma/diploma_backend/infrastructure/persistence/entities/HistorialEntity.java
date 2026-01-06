package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "historial", schema = "core")
@Data
public class HistorialEntity {
    @Id
    @GeneratedValue
    @Column(name = "id", columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "codigo_historial", unique = true, length = 500, nullable = true)
    private String codigoHistorial;

    @Column(name = "dato_historial", unique = true, length = 500, nullable = true)
    private String datoHistorial;

    @Column(name = "accion_historial", unique = true, length = 500, nullable = true)
    private String accionHistorial;

    @Column(name = "estado_historial", length = 500, nullable = true)
    private String estadoHistorial;

    @Column(name = "descripcion_historial", length = 500, nullable = true)
    private String descripcionHistorial;

    @Column(name = "date_create", length = 100, nullable = true)
    private String dateCreate;

    @Column(name = "date_update", length = 100, nullable = true)
    private String dateUpdate;

    @Column(name = "date_delete", length = 100, nullable = true)
    private String dateDelete;

    // @OneToMany(mappedBy = "departamentos", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    // private List<Distritos> idDistritos;

    // @OneToMany(mappedBy = "departamentos", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    // private List<UnidadesEducativas> idUnidadesEducativas;
}
