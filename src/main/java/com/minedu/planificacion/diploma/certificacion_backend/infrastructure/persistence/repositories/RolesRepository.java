package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RolesRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public Map<String, Object> findAllRolesActivos() {
        String sql = """
            select r.id, r.rol, r.nombre, r.descripcion
            from usuarios.roles r
            where _estado = 'ACTIVO';
        """;

        return jdbcTemplate.queryForMap(sql);
    }

    public Map<String, Object> findByRol(String rol) {
        String sql = """
            select r.id as id, r.rol as rol, r.nombre as nombre, r.descripcion as descripcion
            from usuarios.roles r
            where _estado = 'ACTIVO' and r.rol = ?
        """;

        return jdbcTemplate.queryForMap(sql, rol);
    }
}

