package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

/**
 * DTO para parámetros de paginación
 */
@Getter
@Builder
@ToString
public class PaginacionRequestDto {

    /**
     * Número de página (mínimo 1)
     */
    @Min(value = 1, message = "La página debe ser mayor a 0")
    private final Integer pagina;

    /**
     * Límite de registros por página (máximo 100)
     */
    @Min(value = 1, message = "El límite debe ser mayor a 0")
    @Max(value = 100, message = "El límite no puede exceder 100 registros")
    private final Integer limite;

    /**
     * Término de búsqueda opcional
     */
    private final String busqueda;

    /**
     * Crea una instancia con valores por defecto
     */
    public static PaginacionRequestDto porDefecto() {
        return PaginacionRequestDto.builder()
            .pagina(1)
            .limite(10)
            .busqueda("")
            .build();
    }

    /**
     * Crea una instancia validando y normalizando los valores
     */
    public static PaginacionRequestDto crear(Integer pagina, Integer limite, String busqueda) {
        return PaginacionRequestDto.builder()
            .pagina(pagina != null && pagina > 0 ? pagina : 1)
            .limite(limite != null && limite > 0 ? limite : 10)
            .busqueda(busqueda != null ? busqueda.trim() : "")
            .build();
    }
}
