package com.minedu.planificacion.diploma.certificacion_backend.presentation.requests.precios;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PreciosInsertRequest {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 3, max = 50, message = "El nombre debe tener entre 3 y 50 caracteres")
    @Pattern(
        regexp = "^[a-zñáéíóú ]+$",
        message = "El nombre solo debe contener letras minúsculas y espacios"
    )
    private String nombrePrecio;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.00", inclusive = true, message = "El precio mínimo es 0")
    @DecimalMax(value = "1000000.00", inclusive = true, message = "El precio máximo es 1,000,000")
    @Digits(integer = 12, fraction = 2, message = "El precio debe tener máximo 12 dígitos y 2 decimales")
    private BigDecimal precio;

    @NotBlank(message = "La moneda es obligatoria")
    @Size(max = 30, message = "La moneda debe tener máximo 30 caracteres")
    @Pattern(regexp = "^[a-z ]+$", message = "La moneda solo debe contener letras minúsculas y espacios")
    private String moneda;

    @NotBlank(message = "La abreviatura es obligatoria")
    @Size(max = 30, message = "La abreviatura debe tener máximo 30 caracteres")
    @Pattern(regexp = "^[a-z]+$", message = "La abreviatura solo debe contener letras minúsculas sin espacios")
    private String monedaAbreviatura;

    @Size(max = 30, message = "La descripción debe tener máximo 30 caracteres")
    @Pattern(regexp = "^[a-zñáéíóú ]*$", message = "La descripción solo debe contener letras minúsculas y espacios")
    private String descripcion;
}
