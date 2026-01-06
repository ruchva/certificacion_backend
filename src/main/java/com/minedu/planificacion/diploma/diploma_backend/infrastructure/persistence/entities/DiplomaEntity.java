package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities;

import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "diplomas", schema = "operativo")
@Data
public class DiplomaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_diploma")
    private Long id;

    @Column(name = "id_tramite", nullable = false)
    private Long idTramite;
    @Column(name = "departamento", nullable = false, length = 50)
    private String departamento;
    @Column(name = "especialidad", nullable = false, length = 100)
    private String especialidad;
    @Column(name = "nombre_completo", nullable = false, length = 200)
    private String nombreCompleto;
    @Column(name = "lugar_nacimiento", nullable = false, length = 100)
    private String lugarNacimiento;
    @Column(name = "fecha_nacimiento", nullable = false, length = 200)
    private String fechaNacimiento;
    @Column(name = "num_serie", nullable = false, length = 200)
    private String numSerie;
    @Column(name = "url_diploma_generado", nullable = true, length = 200)
    private String urlDiplomaGenerado;
    @Column(name = "url_diploma_firmado", nullable = true, length = 200)
    private String urlDiplomaFirmado;
    @Column(name = "diploma_generado", nullable = true, length = 200)
    private String diplomaGenerado;
    @Column(name = "diploma_firmado", nullable = true, length = 200)
    private String diplomaFirmado;
    @Column(name = "codigo_qr", nullable = true, length = 400)
    private String codigoQr;
    @Column(name = "firma_1", nullable = true, length = 400)
    private String firma1;
    @Column(name = "fecha_emision", nullable = false)
    private Date fechaEmision;
    @Column(name = "lote_impresion", nullable = true)
    private Long loteImpresion;
    @Column(name = "tipo_diploma", nullable = false, length = 20)
    private String tipoDiploma;
    @Column(name = "tipo_serie", nullable = true, length = 20)
    private String tipoSerie;
    @Column(name = "ciudad_emision", nullable = false, length = 100)
    private String ciudadEmision;
    @Column(name = "dia_emision", nullable = false, length = 10)
    private String diaEmision;
    @Column(name = "mes_anio_emision", nullable = false, length = 100)
    private String mesAnioEmision;
    @Column(name = "codigo_barra", nullable = true, length = 400)
    private String codigoBarra;
    @Column(name = "firma_2", nullable = true, length = 400)
    private String firma2;
    @Column(name = "cargo_1", nullable = true, length = 400)
    private String cargo1;
    @Column(name = "cargo_2", nullable = true, length = 400)
    private String cargo2;
    @Column(name = "fecha_firma", nullable = true)
    private Date fechaFirma;
    //
    @Column(name = "sigla", nullable = true, length = 4)
    private String sigla;
    @Column(name = "gestion", nullable = true)
    private Integer gestion;
    @Column(name = "secuencial", nullable = true)
    private Integer secuencial;
    @Column(name = "codigo_verificacion", nullable = true, length = 100)
    private String codigoVerificacion;
    @Column(name = "cod_verificacion_amigable", nullable = true, length = 15)
    private String codVerificacionAmigable;

    @ManyToOne
    @JoinColumn(name = "lote_impresion", referencedColumnName = "id_lote", insertable = false, updatable = false)
    private LoteImpresionEntity loteImpresionEntity;

    @ManyToOne
    @JoinColumn(name = "id_tramite", referencedColumnName = "id_tramite", insertable = false, updatable = false)
    private TramitesEntity tramitesEntity;

}
