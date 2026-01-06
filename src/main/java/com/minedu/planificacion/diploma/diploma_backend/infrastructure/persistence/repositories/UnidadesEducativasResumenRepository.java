package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaResumenDepartamentoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaResumenPorDepartamentoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaResumenPorDistritoDto;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.UnidadEducativaResumenDepartamentoMapper;
import com.minedu.planificacion.diploma.diploma_backend.shared.Utils;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class UnidadesEducativasResumenRepository {

    @Autowired
    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    private static final String PARAM_ID_DEPARTAMENTO = "idDepartamento";
    private static final String PARAM_ID_DISTRITO = "idDistrito";
    private static final String PARAM_LIMITE = "limite";
    private static final String PARAM_OFFSET = "offset";
    private static final String PARAM_BUSQUEDA = "busqueda";
    private static final String PARAM_GESTION = "gestion";

    /**
     * Obtiene el resumen de unidades educativas por distrito dentro de un
     * departamento.
     *
     * Lógica del estado:
     * Cada distrito puede tener varios lotes de impresión. El estado final del
     * distrito
     * se construye consolidando los estados de todos sus lotes:
     *
     * - Si algún lote tiene estado NULL -> el distrito se considera sin generación.
     * - Si no hay NULL pero existe estado 1 -> el distrito está generado.
     * - Si todos los lotes tienen estado 2 -> el distrito está firmado.
     */
    public List<UnidadEducativaResumenPorDepartamentoDto> listaPorDepartamentoResumenPaginado(
            int idDepartamento, int limite, int offset, String buscar) {

        String filtro = "";
        if (buscar != null && !buscar.isEmpty()) {
            filtro = """
                        AND (
                            v.nombre_departamento ILIKE :busqueda
                            OR v.nombre_distrito ILIKE :busqueda
                            OR v.cod_ue_id::text ILIKE :busqueda
                            OR v.codigo_rude ILIKE :busqueda
                            OR v.estado_tramite ILIKE :busqueda
                        )
                    """;
        }

        String sql = """
                WITH data AS (
                    SELECT
                        v.nombre_departamento AS departamento,
                        v.codigo_distrito AS id_distrito,
                        v.nombre_distrito AS distrito,
                        COUNT(DISTINCT v.cod_ue_id) AS total_unidades_educativas,
                        COUNT(*) FILTER (WHERE v.estado_tramite = 'RZ') AS total_rezagados,
                        --se considera valido si ya esta en la bandeja del Jefe de Legalizacion
                        -- o si el diploma ya fue generado
                        -- p si el diploma esta en estado pendiente
                        COUNT(*) FILTER (WHERE v.estado_tramite IN ('JL', 'DP', 'DG')) AS total_validos,
                        COUNT(*) FILTER (WHERE v.estado_tramite IN ('OD')) AS total_observados,
                        COUNT(*) AS total_estudiantes,
                        :gestion || '/' ||
                        REPLACE(v.nombre_departamento, '%20', ' ') || '/' ||
                        v.codigo_distrito || '/firmado_acta_autorizacion_emision_distrito_' ||
                        v.codigo_distrito || '.pdf' AS path_archivo
                    FROM operativo.vw_estudiantes_diploma_documento_6to v
                    WHERE v.codigo_departamento = :idDepartamento
                    """ + filtro + """
                    GROUP BY v.nombre_departamento, v.codigo_distrito, v.nombre_distrito
                )
                SELECT
                    d.departamento,
                    d.id_distrito,
                    d.distrito,
                    d.total_unidades_educativas,
                    d.total_unidades_educativas AS unidades_educativas,
                    d.total_estudiantes,
                    d.total_rezagados,
                    d.total_validos,
                    d.total_observados,
                    COUNT(*) OVER() AS total_registros,
                    SUM(total_estudiantes) OVER() AS total_estudiantes_general,
                    CASE WHEN dd.file_path IS NOT NULL THEN TRUE ELSE FALSE END AS firma_digital_estado,
                    dd.file_path AS firma_digital_path,
                    SUM(li.cantidad) AS cantidad_impresion,
                    CASE
                        WHEN COUNT(*) FILTER (WHERE li.estado IS NULL) > 0 THEN NULL
                        ELSE MIN(li.estado)
                    END AS estado
                    -- null sin generacion
                    -- 1 Diploma Generado
                    -- 2 Diploma Firmado
                FROM data d
                LEFT JOIN operativo.diploma_documentos dd ON dd.file_path = d.path_archivo AND dd.estado = 'ACTIVO'
                LEFT JOIN operativo.lotes_impresion li on d.id_distrito = li.id_distrito
                GROUP BY
                    d.departamento,
                    d.id_distrito,
                    d.distrito,
                    d.total_unidades_educativas,
                    d.total_estudiantes,
                    d.total_rezagados,
                    d.total_validos,
                    d.total_observados,
                    dd.file_path
                ORDER BY d.total_unidades_educativas DESC, d.total_estudiantes DESC
                LIMIT :limite OFFSET :offset;
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue(PARAM_GESTION, Utils.getAnio())
                .addValue(PARAM_ID_DEPARTAMENTO, idDepartamento)
                .addValue(PARAM_LIMITE, limite)
                .addValue(PARAM_OFFSET, offset);

        if (buscar != null && !buscar.isEmpty()) {
            params.addValue(PARAM_BUSQUEDA, "%" + buscar + "%");
        }

        return namedParameterJdbcTemplate.query(sql, params,
                new BeanPropertyRowMapper<>(UnidadEducativaResumenPorDepartamentoDto.class));
    }

    public List<UnidadEducativaResumenDepartamentoDto> listaDepartamentoResumenPaginado(int idDepartamento, int limite,
            int offset, String buscar) {
        String filtro = "";
        if (buscar != null && !buscar.isEmpty()) {
            filtro = """
                        AND (
                            v.nombre_departamento ILIKE :busqueda
                            OR v.nombre_distrito ILIKE :busqueda
                            OR v.cod_ue_id::text ILIKE :busqueda
                            OR v.codigo_rude ILIKE :busqueda
                            OR v.estado_tramite ILIKE :busqueda
                        )
                    """;
        }

        String sql = """
                with totalestudiantesgeneral as (
                     SELECT COUNT(*) AS total_estudiantes_general
                     FROM operativo.vw_estudiantes_diploma_documento_6to v
                     WHERE v.codigo_departamento = :idDepartamento
                )
                SELECT
                    MAX(v.nombre_departamento_ue) AS departamento,
                    v.codigo_distrito as id_distrito,
                    v.nombre_distrito as distrito,
                    COUNT(distinct v.cod_ue_id)   AS total_unidades_educativas,
                    COUNT(distinct v.cod_ue_id)   AS unidades_educativas,
                    COUNT(distinct v.codigo_rude) AS total_estudiantes,
                    COUNT(distinct v.codigo_rude) filter (where v.estado_tramite = 'RZ')                AS total_rezagados,
                    COUNT(distinct v.codigo_rude) filter (where v.estado_tramite in ('JL', 'DP', 'DG')) AS total_validos,
                    COUNT(distinct v.codigo_rude) filter (where v.estado_tramite in ('OD'))             AS total_observados,
                    COUNT(*) over() AS total_registros,
                    MAX(t.total_estudiantes_general) AS total_estudiantes_general,
                    (dd.file_path is not null) AS firma_digital_estado,
                    dd.file_path AS firma_digital_path,
                    SUM(li.cantidad) AS cantidad_impresion,
                    CASE
                        WHEN COUNT(*) FILTER (WHERE li.estado IS NULL) > 0 THEN NULL
                        ELSE MIN(li.estado)
                    END AS estado,
                    COUNT(*) FILTER (WHERE v.estado_tramite NOT IN ('PC')) AS revision_tecnica,
                    COUNT(*) FILTER (WHERE v.estado_matricula IN ('PROMOVIDO', 'REPROBADO')) AS notas_finales
                    FROM operativo.vw_estudiantes_diploma_documento_6to v
                    LEFT JOIN operativo.diploma_documentos dd on dd.file_path = :gestion
                     || '/'
                     || replace(v.nombre_departamento_ue, '%20', ' ')
                     || '/'
                     || v.codigo_distrito
                     || '/firmado_acta_autorizacion_emision_distrito_'
                     || v.codigo_distrito
                     || '.pdf'
                     LEFT JOIN operativo.lotes_impresion li ON v.codigo_distrito = li.id_distrito
                     CROSS JOIN totalestudiantesgeneral t
                     WHERE v.codigo_departamento = :idDepartamento
                     """ + filtro + """
                        GROUP BY v.codigo_distrito, v.nombre_distrito, dd.file_path
                        ORDER BY v.nombre_distrito asc
                    LIMIT :limite OFFSET :offset
                        """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("gestion", Integer.valueOf(Utils.getAnio()))
                .addValue("idDepartamento", idDepartamento)
                .addValue("limite", limite)
                .addValue("offset", offset)
                .addValue("busqueda", buscar);

        List<UnidadEducativaResumenDepartamentoDto> resultado = namedParameterJdbcTemplate.query(sql, params,
                new UnidadEducativaResumenDepartamentoMapper());
        return resultado.isEmpty() ? new ArrayList<>() : resultado;
    }

    /**
     * Obtiene el resumen de unidades educativas por distrito (agrupado por UEs)
     * Usando la vista consolidada operativo.vw_estudiantes_diploma_documento_6to
     */
    public List<UnidadEducativaResumenPorDistritoDto> listaPorDistritoResumenPaginado(
            int idDistrito, int limite, int offset, String buscar) {

        String filtro = "";
        if (buscar != null && !buscar.isEmpty()) {
            filtro = """
                        AND (
                            v.cod_ue_id::text ILIKE :busqueda
                            OR v.nombre_unidad_educativa ILIKE :busqueda
                            OR v.codigo_rude ILIKE :busqueda
                            OR v.estado_tramite ILIKE :busqueda
                        )
                    """;
        }

        String sql = """
                WITH data AS (
                    SELECT
                        v.cod_ue_id AS codigo_sie_ue,
                        v.nombre_unidad_educativa AS unidad_educativa,
                        COUNT(*) AS total_estudiantes,
                        COUNT(*) FILTER (WHERE v.estado_tramite = 'RZ') AS total_rezagados,
                        COUNT(*) FILTER (WHERE v.estado_tramite = 'OD') AS total_observados,
                        COUNT(*) FILTER (WHERE v.estado_tramite IN ('PC', 'TL', 'JL')) AS total_pendientes,
                        COUNT(*) FILTER (WHERE v.archivo_declaracion_jurada_firmada_estado IS TRUE) AS total_firmados,
                        COUNT(*) FILTER (WHERE v.archivo_declaracion_jurada_estado IS TRUE) AS total_generados
                    FROM operativo.vw_estudiantes_diploma_documento_6to v
                    WHERE v.codigo_distrito = :idDistrito
                    """ + filtro + """
                    GROUP BY v.cod_ue_id, v.nombre_unidad_educativa
                )
                SELECT
                    d.codigo_sie_ue,
                    d.unidad_educativa,
                    d.total_estudiantes,
                    d.total_rezagados,
                    d.total_observados,
                    d.total_pendientes,
                    d.total_generados,
                    d.total_firmados,
                    COUNT(*) OVER() AS total_registros
                FROM data d
                ORDER BY d.total_estudiantes DESC, d.unidad_educativa ASC
                LIMIT :limite OFFSET :offset;
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue(PARAM_ID_DISTRITO, idDistrito)
                .addValue(PARAM_LIMITE, limite)
                .addValue(PARAM_OFFSET, offset);

        if (buscar != null && !buscar.isEmpty()) {
            params.addValue(PARAM_BUSQUEDA, "%" + buscar + "%");
        }

        return namedParameterJdbcTemplate.query(sql, params,
                new BeanPropertyRowMapper<>(UnidadEducativaResumenPorDistritoDto.class));
    }
}
