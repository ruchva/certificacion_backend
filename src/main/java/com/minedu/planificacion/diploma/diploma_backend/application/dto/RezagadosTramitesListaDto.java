package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import java.util.Date;

import lombok.Data;

@Data
public class RezagadosTramitesListaDto {
    private Integer idTramite;
    private String codigoRude;
    private String estado;
    private Date fechaRegistro;
    private Date fechaLimite;
    private Integer observacion;
    private Integer idRevisor;
    private String tipoTramite;
    private String usuarioRegistro;
    private Date fechaModificacion;
    private String usuarioModificacion;
    private Boolean esRezagado;
    private String estadoAnterior;
}
