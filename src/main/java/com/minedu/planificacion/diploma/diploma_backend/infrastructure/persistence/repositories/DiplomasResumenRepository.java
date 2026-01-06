package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.DistritoDiplomasResumenDto;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class DiplomasResumenRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    private final RowMapper<DistritoDiplomasResumenDto> distritoResumenMapper = (rs, rowNum) -> DistritoDiplomasResumenDto.builder()
            .id(rs.getLong("id"))
            .nombre(rs.getString("nombre"))
            .totalDiplomas(rs.getInt("total_diplomas"))
            .firmadosDiplomas(rs.getInt("firmados_diplomas"))
            .build();

    public Optional<DistritoDiplomasResumenDto> findResumenPorDistrito(Long idDistrito) {
        String sql = """
                SELECT
                    tr.codigo_distrito AS id,
                    tr.nombre_distrito AS nombre,
                    COALESCE(SUM(CASE WHEN d.url_diploma_generado IS NOT NULL THEN 1 ELSE 0 END), 0) AS total_diplomas,
                    COALESCE(SUM(CASE WHEN d.url_diploma_firmado IS NOT NULL THEN 1 ELSE 0 END), 0) AS firmados_diplomas
                FROM operativo.vw_estudiantes_diploma_documento_6to tr
                LEFT JOIN operativo.diplomas d ON d.id_tramite = tr.id_tramite
                WHERE tr.codigo_distrito = :idDistrito
                GROUP BY tr.codigo_distrito, tr.nombre_distrito
                """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("idDistrito", idDistrito);

        List<DistritoDiplomasResumenDto> resultados = jdbcTemplate.query(sql, params, distritoResumenMapper);
        return resultados.stream().findFirst();
    }
}
