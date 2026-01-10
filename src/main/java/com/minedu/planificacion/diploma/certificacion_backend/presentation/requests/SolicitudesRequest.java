package com.minedu.planificacion.diploma.certificacion_backend.presentation.requests;

import java.time.LocalDate;
import java.util.List;

import lombok.Data;

@Data
public class SolicitudesRequest {
    private String cedulaIdentidad;
    private String complemento;
    private LocalDate fechaNacimiento;
    private String nombres;
    private String primerApellido;
    private String segundoApellido;
    private String correoElectronico;
    private String numeroSerieDiploma;
    private String anioEmisionDiploma;
    private List<CantidadRequest> cantidad;
}
