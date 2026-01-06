package com.minedu.planificacion.diploma.diploma_backend.domain.events;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public class ActaFirmadaCargadaEvent {
    private final int codigoDistrito;
    private final int gestion;
}
