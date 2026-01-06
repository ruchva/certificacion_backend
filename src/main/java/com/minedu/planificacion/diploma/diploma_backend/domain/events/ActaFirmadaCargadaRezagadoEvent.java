package com.minedu.planificacion.diploma.diploma_backend.domain.events;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ActaFirmadaCargadaRezagadoEvent {
    private final String codigoRude;
    private final int gestion;
}
