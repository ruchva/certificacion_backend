package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import lombok.Data;

@Data
public class ModuloPadreDto {

    private String id;

    public ModuloPadreDto() {}
    public ModuloPadreDto(String id) {
        this.id = id;
    }

}
