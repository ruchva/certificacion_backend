package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import com.minedu.planificacion.diploma.certificacion_backend.domain.models.SoftkeyTokenModel;

import lombok.Value;

@Value
public class SoftkeyTokenResponse {
    Long id;
    String username;
    Integer idDepartamento;
    String filePath;

    public static SoftkeyTokenResponse fromModel(SoftkeyTokenModel model) {
        return new SoftkeyTokenResponse(model.getId(), model.getUsername(), model.getIdDepartamento(),
                model.getFilePath());
    }
}
