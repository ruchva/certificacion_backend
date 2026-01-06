package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.time.LocalDate;
import java.util.Date;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RezagadosDocumentosRepository {
    @Autowired
    private NamedParameterJdbcTemplate jdbc;

    public  Map<String, Object> estudiante(String codigoRude) {
        String sql = """
                select
                codigo_rude,
                cod_ue_id,
                gestion,
                nombre_unidad_educativa,
                ap_paterno,
                ap_materno,
                nombre,
                fecha_nacimiento,
                genero,
                empareja_sereci,
                cedula,
                expedido_id,
                dni,
                paralelo,
                estado_matricula,
                estado_proceso,
                provincia,
                localidad,
                pais,
                nombre_departamento,
                nombre_departamento_ue,
                codigo_departamento,
                nombre_distrito,
                codigo_distrito,
                archivo_foto_digital_estado,
                archivo_foto_digital,
                archivo_declaracion_jurada_estado,
                archivo_declaracion_jurada,
                archivo_declaracion_jurada_firmada_estado,
                archivo_declaracion_jurada_firmada,
                id_tramite,
                estado_tramite,
                es_rezagado
                from operativo.vw_estudiantes_diploma_documento_6to
                where codigo_rude = :codigoRude
                """;

        return jdbc.queryForMap(sql, Map.of("codigoRude", codigoRude));
    }
}
