package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.math.BigInteger;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TramitesSolicitudesRepository {
     @Autowired
    private JdbcTemplate jdbcTemplate;

    public Map<String, Object> insertar(UUID idSolicitud, BigInteger idReglaCostos, String codigoSolicitud) {
        String sql = """
            insert into servicios.tramites (id_solicitud, id_regla_costo, codigo_solicitud)
            values (?, ?, ?) returning id_tramite, id_solicitud, id_regla_costo
        """;

        return jdbcTemplate.queryForMap(
            sql,
            idSolicitud,
            idReglaCostos,
            codigoSolicitud
        );
    }
}
