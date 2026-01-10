package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class NacionalidadRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> lista() {
        String sql = """
                    select
                    nt.id_nacionalidad_tipo as id_nacionalidad_tipo,
                    nt.nacionalidad as nacionalidad,
                    nt.descripcion as descripcion
                    from servicios.nacionalidad_tipo nt
                """;

        return jdbcTemplate.queryForList(sql);
    }
}
