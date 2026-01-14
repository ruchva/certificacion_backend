package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.certificacion_backend.presentation.requests.SolicitudesRequest;

@Repository
public class SolicitudesRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public Map<String, Object> insertar(SolicitudesRequest solicitudesRequest, String codigoSolicitud) {
        String sql = """
                    insert into servicios.solicitudes (
                        cedula_identidad,
                        complemento,
                        fecha_nacimiento,
                        nombres,
                        primer_apellido,
                        segundo_apellido,
                        correo_electronico,
                        numero_serie_diploma,
                        anio_emision_diploma,
                        codigo_solicitud
                    ) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) returning
                    id_solicitud,
                    id_numero_solicitud,
                    numero_solicitud,
                    cedula_identidad,
                    complemento,
                    fecha_nacimiento,
                    nombres,
                    primer_apellido,
                    segundo_apellido,
                    correo_electronico,
                    numero_serie_diploma,
                    anio_emision_diploma,
                    codigo_solicitud
                """;

        return jdbcTemplate.queryForMap(
                sql,
                solicitudesRequest.getCedulaIdentidad(),
                solicitudesRequest.getComplemento(),
                solicitudesRequest.getFechaNacimiento(), // LocalDate o String "YYYY-MM-DD"
                solicitudesRequest.getNombres(),
                solicitudesRequest.getPrimerApellido(),
                solicitudesRequest.getSegundoApellido(),
                solicitudesRequest.getCorreoElectronico(),
                solicitudesRequest.getNumeroSerieDiploma(),
                solicitudesRequest.getAnioEmisionDiploma(),
                codigoSolicitud
            );
    }
}