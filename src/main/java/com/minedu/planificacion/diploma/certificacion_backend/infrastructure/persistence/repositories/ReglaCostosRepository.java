package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ReglaCostosRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public Map<String, Object> buscar(UUID idServicio, Integer idNacionalidadTipo, Integer idPrecio) {
        String sql = """
                    select
                    id_regla_costo,
                    id_servicio,
                    id_nacionalidad_tipo,
                    id_precio,
                    fecha_creacion
                    from servicios.regla_costos
                    where id_servicio = ? and id_nacionalidad_tipo = ? and id_precio = ?
                """;

        List<Map<String, Object>> resultados = jdbcTemplate.queryForList(
                sql,
                idServicio,
                idNacionalidadTipo,
                idPrecio);

        return resultados.isEmpty() ? null : resultados.get(0);
    }
}
