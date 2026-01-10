package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PreciosRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> lista() {
        String sql = """
                    select
                    p.id_precio as id_precio,
                    p.nombre_precio as nombre_precio,
                    p.precio as precio,
                    p.moneda as moneda,
                    p.moneda_abreviatura as moneda_abreviatura,
                    p.descripcion as descripcion,
                    P.fecha_creacion as fecha_creacion
                    from servicios.precios p
                """;

        return jdbcTemplate.queryForList(sql);
    }
}
