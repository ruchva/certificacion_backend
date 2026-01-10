package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ServiciosRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> lista() {
        String sql = """
                    select
                    id_servicio,
                    id_numero_servicio,
                    numero_servicio,
                    nombre_servicio,
                    descripcion,
                    estado_servicio,
                    fecha_creacion
                    from servicios.servicios s
                """;

        return jdbcTemplate.queryForList(sql);
    }
}
