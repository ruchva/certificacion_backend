package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.List;

import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.RezagadosListaUsuariosDto;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.RezagadosListaUsuariosRowMapper;

@Repository
public class RezagadosListaUsuariosRepository {
    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public RezagadosListaUsuariosRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    public List<RezagadosListaUsuariosDto> listaUsuarios(String codigoRude) {

        String sql = String.format("""
                select
                u.id as id_usuario,
                u.usuario as usuario,
                u.id_persona as id_persona,
                r.nombre as rol_nombre,
                r.rol as rol,
                p.id_departamento as id_departamento,
                p.id_distrito as id_distrito
                from usuarios.usuarios u
                inner join usuarios.usuarios_roles ur on u.id = ur.id_usuario
                inner join usuarios.roles r on r.id = ur.id_rol
                inner join usuarios.personas p on u.id_persona = p.id
                where r.rol = 'TECSDE' and p.id_departamento = (
                    select e.codigo_departamento
                    from sie_fdw.vw_datos_estudiantes_6to e
                    where e.codigo_rude = :codigoRude
                )
                """);

        MapSqlParameterSource params = new MapSqlParameterSource().addValue("codigoRude", codigoRude);

        return namedParameterJdbcTemplate.query(sql, params, new RezagadosListaUsuariosRowMapper());
    }
}
