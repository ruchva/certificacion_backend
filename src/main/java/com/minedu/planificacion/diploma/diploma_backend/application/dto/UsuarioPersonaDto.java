package com.minedu.planificacion.diploma.diploma_backend.application.dto;

public interface UsuarioPersonaDto {
    Long getIdUsuario();
    Long getIdPersona();
    String getUsuario();
    String getRol();
    String getRolNombre();
    String getNombres();
    String getPrimerApellido();
    String getSegundoApellido();
    Long getIdDepartamento();
    Long getIdDistrito();
    String getNombreDepartamento();
    String getNombreDistrito();
}
