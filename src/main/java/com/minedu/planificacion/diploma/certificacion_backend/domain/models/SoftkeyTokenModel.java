package com.minedu.planificacion.diploma.certificacion_backend.domain.models;

import lombok.Builder;
import lombok.Value;

/**
 * Representa la metadata que relaciona a un usuario con el archivo .p12
 * almacenado en el bucket de tokens.
 */
@Value
@Builder
public class SoftkeyTokenModel {
    Long id;
    String username;
    Integer idDepartamento;
    String filePath;
}
