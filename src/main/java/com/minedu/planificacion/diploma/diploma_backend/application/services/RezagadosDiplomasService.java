package com.minedu.planificacion.diploma.diploma_backend.application.services;

public interface RezagadosDiplomasService {
    public String enviarDiplomasFirmaPorCodigoDistritoAsync(int codigoDistrito, String codigoRude, String username, String pin);
}
