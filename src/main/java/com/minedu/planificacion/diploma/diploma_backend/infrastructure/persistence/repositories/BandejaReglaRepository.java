package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.BandejaReglaViewDto;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class BandejaReglaRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public List<BandejaReglaViewDto> findReglasByRolAndBandeja(String rol, String bandeja) {
        String sql = """
            SELECT 
                id,
                codigo_rol,
                bandeja_codigo,
                estado_codigo,
                estado_matricula AS filtro_estado_matricula
            FROM operativo.v_bandeja_regla_detalle
            WHERE codigo_rol = :rol
              AND bandeja_codigo = :bandeja
              AND activo = true
        """;

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("rol", rol)
                .addValue("bandeja", bandeja);

        return jdbcTemplate.query(sql, params, new BeanPropertyRowMapper<>(BandejaReglaViewDto.class));
    }
}
