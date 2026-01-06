package com.minedu.planificacion.diploma.diploma_backend.domain.events;

import org.springframework.context.ApplicationEvent;

import lombok.Getter;

@Getter
public class FotografiaCargadaEvent extends ApplicationEvent {

    private final String codigoRude;
    private final String tipoImagen;

    public FotografiaCargadaEvent(Object source, String codigoRude, String tipoImagen) {
        super(source);
        this.codigoRude = codigoRude;
        this.tipoImagen = tipoImagen;
    }
}
