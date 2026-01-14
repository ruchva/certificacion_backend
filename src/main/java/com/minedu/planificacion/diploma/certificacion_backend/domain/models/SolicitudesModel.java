package com.minedu.planificacion.diploma.certificacion_backend.domain.models;

import java.math.BigInteger;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import lombok.Data;

@Data
public class SolicitudesModel {
    private UUID idSolicitud;
    private BigInteger idNumeroSolicitud;
    private String codigoSolicitud;
    private String numeroSolicitud;
    private String cedulaIdentidad;
    private String complemento;
    private LocalDate fechaNacimiento;
    private String nombres;
    private String primerApellido;
    private String segundoApellido;
    private String correoElectronico;
    private String numeroSerieDiploma;
    private String anioEmisionDiploma;
    private LocalDateTime fechaCreacion;
    private List<Map<String, Object>> listaRegistro;
}
