package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "unidades_educativas_dependencias", schema = "core")
@Data
public class UnidadesEducativasDependenciasEntity {
    @Id
    @GeneratedValue
    @Column(name = "id", columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "codigo_dependencia", unique = true, length = 500, nullable = true)
    private String codigoDependencia;

    @Column(name = "nombre_dependencia", unique = true, length = 500, nullable = true)
    private String nombreDependencia;

    @Column(name = "estado_dependencia", length = 500, nullable = true)
    private String estadoDependencia;

    @Column(name = "descripcion_dependencia", length = 500, nullable = true)
    private String descripcionDependencia;

    @Column(name = "date_create", length = 100, nullable = true)
    private String dateCreate;

    @Column(name = "date_update", length = 100, nullable = true)
    private String dateUpdate;

    @Column(name = "date_delete", length = 100, nullable = true)
    private String dateDelete;



    // @OneToMany(mappedBy = "departamentos", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    // private List<UnidadesEducativas> idUnidadesEducativas;
}
