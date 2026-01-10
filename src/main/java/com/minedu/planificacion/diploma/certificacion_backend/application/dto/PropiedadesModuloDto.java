package com.minedu.planificacion.diploma.certificacion_backend.application.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PropiedadesModuloDto {

    private Integer orden;
    private String descripcion;
    private String icono;

}
/*
 * {"orden": 1, "descripcion": "Sección principal"}
 * {"icono": "home", "orden": 1, "descripcion":
 * "Vista de bienvenida con características del sistema"}
 * {"icono": "home", "orden": 1, "descripcion":
 * "Vista de bienvenida con características del sistema para el director de unidad educativa"
 * }
 * {"orden": 2, "descripcion": "Sección de configuraciones"}
 * {"icono": "manage_accounts", "orden": 1, "descripcion":
 * "Control de usuarios del sistema"}
 * {"icono": "tune", "orden": 2, "descripcion":
 * "Parámetros generales del sistema"}
 * {"icono": "widgets", "orden": 3, "descripcion": "Gestión de módulos"}
 * {"icono": "verified_user", "orden": 4, "descripcion":
 * "Control de permisos para los usuarios"}
 * {"icono": "admin_panel_settings", "orden": 5, "descripcion":
 * "Control de roles para los usuarios"}
 * {"orden": 3, "descripcion": "Sección lista de unidades educativas"}
 * {"icono": "groupIcon", "orden": 1, "descripcion":
 * "Información de estudiantes"}
 * {"orden": 4, "descripcion": "Sección para configurar perfil"}
 * {"icono": "person", "orden": 1, "descripcion":
 * "Información del perfil de usuario que inicio sesión"}
 */