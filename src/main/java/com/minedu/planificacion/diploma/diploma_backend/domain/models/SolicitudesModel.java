package com.minedu.planificacion.diploma.diploma_backend.domain.models;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Data;

@Data
public class SolicitudesModel {
    private UUID idSolicitud;
    private Integer idNumeroSolicitud;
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
    private String destinoSolicitud;
    private LocalDateTime fechaCreacion;
}
