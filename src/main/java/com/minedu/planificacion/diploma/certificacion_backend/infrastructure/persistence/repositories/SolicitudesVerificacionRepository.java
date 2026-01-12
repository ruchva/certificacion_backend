package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SolicitudesVerificacionRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public Boolean verificar(
        String cedulaIdentidad,
        LocalDate fechaNacimiento,
        String nombre,
        String primerApellido,
        String segundoApellido,
        String anioEmisionDiploma
    ) {
        String sql = """
            select exists (
                select 1
                from servicios.vw_estudiantes_diploma_documento_6to e
                where e.cedula = ?
                and e.fecha_nacimiento = ?
                and e.nombre = ?
                and e.ap_paterno = ?
                and e.ap_materno = ?
                and e.gestion = ?
            )
        """;

        return jdbcTemplate.queryForObject(
            sql,
            Boolean.class,
            cedulaIdentidad,
            fechaNacimiento,
            nombre,
            primerApellido,
            segundoApellido,
            Integer.parseInt(anioEmisionDiploma)
        );
    }
}
