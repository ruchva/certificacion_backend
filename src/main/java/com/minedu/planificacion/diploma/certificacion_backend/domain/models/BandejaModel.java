package com.minedu.planificacion.diploma.certificacion_backend.domain.models;

import java.math.BigInteger;
import java.time.LocalDate;
import java.util.UUID;

import lombok.Data;

@Data
public class BandejaModel {
    private UUID idSolicitud;
    private Long idNumeroSolicitud;
    private String numeroSolicitud;
    private String codigoSolicitud;
    private String cedulaIdentidad;
    private String complemento;
    private LocalDate fechaNacimiento;
    private String nombres;
    private String primerApellido;
    private String segundoApellido;
    private String correoElectronico;
    private String celular;
    private String numeroSerieDiploma;
    private Integer anioEmisionDiploma;
    private Integer tramitesTotal;
}
