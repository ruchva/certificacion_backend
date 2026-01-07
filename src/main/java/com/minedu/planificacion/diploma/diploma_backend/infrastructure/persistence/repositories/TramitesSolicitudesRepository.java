package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class TramitesSolicitudesRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public Map<String, Object> insertar(UUID idSolicitud, Integer idReglaCostos) {
        String sql = """
            insert into public.tramites_solicitudes (id_solicitud, id_regla_costos)
            values (?, ?) returning id_tramite_solicitud, id_regla_costos, id_solicitud;
        """;

        return jdbcTemplate.queryForMap(
            sql,
            idSolicitud,
            idReglaCostos
        );
    }
}

// @Repository
// public class SolicitudesRepository {
//     @Autowired
//     private JdbcTemplate jdbcTemplate;

//     public Map<String, Object> insertar(SolicitudesRequest solicitudesRequest) {
//         String sql = """
//             insert into public.solicitudes (
//                 cedula_identidad,
//                 complemento,
//                 fecha_nacimiento,
//                 nombres,
//                 primer_apellido,
//                 segundo_apellido,
//                 correo_electronico,
//                 numero_serie_diploma,
//                 anio_emision_diploma
//             ) values (?, ?, ?, ?, ?, ?, ?, ?, ?) returning
//             id_solicitud,
//             id_numero_solicitud,
//             numero_solicitud,
//             cedula_identidad,
//             complemento,
//             fecha_nacimiento,
//             nombres,
//             primer_apellido,
//             segundo_apellido,
//             correo_electronico,
//             numero_serie_diploma,
//             anio_emision_diploma
//         """;

//         return jdbcTemplate.queryForMap(
//             sql,
//             solicitudesRequest.getCedulaIdentidad(),
//             solicitudesRequest.getComplemento(),
//             solicitudesRequest.getFechaNacimiento(), // LocalDate o String "YYYY-MM-DD"
//             solicitudesRequest.getNombres(),
//             solicitudesRequest.getPrimerApellido(),
//             solicitudesRequest.getSegundoApellido(),
//             solicitudesRequest.getCorreoElectronico(),
//             solicitudesRequest.getNumeroSerieDiploma(),
//             solicitudesRequest.getAnioEmisionDiploma()
//         );
//     }
// }