package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SolicitudesServiciosListaRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> buscar(String codigoTramite) {
        String sql = """
            select
            tra.codigo_solicitud as codigo_tramite,
            sol.cedula_identidad as cedula_identidad,
            sol.nombres as nombres,
            sol.primer_apellido as primer_apellido,
            sol.segundo_apellido as segundo_apellido,
            sol.fecha_nacimiento as fecha_nacimiento,
            sol.anio_emision_diploma as anio_emision_diploma,
            ser.numero_servicio as numero_servicio,
            ser.nombre_servicio as nombre_servicio,
            pre.precio as precio,
            pre.moneda as moneda
            from servicios.tramites tra
            inner join servicios.solicitudes sol on tra.id_solicitud = sol.id_solicitud
            inner join servicios.regla_costos regcos on tra.id_regla_costo = regcos.id_regla_costo
            inner join servicios.precios pre on regcos.id_precio = pre.id_precio
            inner join servicios.servicios ser on regcos.id_servicio = ser.id_servicio
            where tra.codigo_solicitud = ?;
        """;

        return jdbcTemplate.queryForList(
            sql,
            codigoTramite
        );
    }
}
