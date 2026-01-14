package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class BandejaRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> bandeja(Long idEstadoTramite) {
        String sql = """
                select
                sol.id_solicitud as id_solicitud,
                sol.id_numero_solicitud as id_numero_solicitud,
                sol.numero_solicitud as numero_solicitud,
                sol.codigo_solicitud as codigo_solicitud,
                sol.cedula_identidad as cedula_identidad,
                sol.complemento as complemento,
                sol.fecha_nacimiento as fecha_nacimiento,
                sol.nombres as nombres,
                sol.primer_apellido as primer_apellido,
                sol.segundo_apellido as segundo_apellido,
                sol.correo_electronico as correo_electronico,
                sol.celular as celular,
                sol.numero_serie_diploma as numero_serie_diploma,
                sol.anio_emision_diploma as anio_emision_diploma,
                count(tra.id_tramite) as tramites_total
                from servicios.solicitudes sol
                inner join servicios.tramites tra on sol.id_solicitud = tra.id_solicitud
                inner join servicios.bandejas ban on tra.id_tramite = ban.id_tramite
                where ban.id_estado_tramite = ?
                group by
                sol.id_solicitud,
                sol.id_numero_solicitud,
                sol.numero_solicitud,
                sol.codigo_solicitud,
                sol.cedula_identidad,
                sol.complemento,
                sol.fecha_nacimiento,
                sol.nombres,
                sol.primer_apellido,
                sol.segundo_apellido,
                sol.correo_electronico,
                sol.celular,
                sol.numero_serie_diploma,
                sol.anio_emision_diploma
                order by sol.id_numero_solicitud desc
                """;

        return jdbcTemplate.queryForList(sql, idEstadoTramite);
    }
}
