package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.certificacion_backend.application.dto.UsuarioPersonaDto;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.UsuarioEntity;

@Repository
public interface UsuariosInformacionRepository extends JpaRepository<UsuarioEntity, Long> {
    @Query(value = """
                SELECT
                u.id as id_usuario,
                u.id_persona as id_persona,
                u.usuario as usuario,
                r.rol as rol,
                r.nombre as rol_nombre,
                p.nombres as nombres,
                p.primer_apellido as primer_apellido,
                p.segundo_apellido as segundo_apellido,
                p.id_departamento as id_departamento,
                p.id_distrito as id_distrito,
                dep.nombre_departamento as nombre_departamento,
                dis.nombre_distrito as nombre_distrito
                FROM usuarios.usuarios u
                INNER JOIN usuarios.usuarios_roles ur on u.id = ur.id_usuario
                INNER JOIN usuarios.roles r on r.id = ur.id_rol
                INNER JOIN usuarios.personas p on u.id_persona = p.id
                LEFT JOIN operativo.departamentos dep on p.id_departamento = dep.id_departamento
                LEFT JOIN operativo.distritos dis on p.id_distrito = dis.id_distrito
                WHERE u.usuario = :usuario
                AND r.rol like :rol
            """, nativeQuery = true)
    UsuarioPersonaDto buscar(@Param("usuario") String usuario, @Param("rol") String rol);

    @Query(value = """
                select
                u.id as id_usuario,
                u.id_persona as id_persona,
                u.usuario as usuario,
                r.rol as rol,
                r.nombre as rol_nombre,
                p.nombres as nombres,
                p.primer_apellido as primer_apellido,
                p.segundo_apellido as segundo_apellido,
                p.id_departamento as id_departamento,
                p.id_distrito as id_distrito,
                dep.nombre_departamento as nombre_departamento,
                dis.nombre_distrito as nombre_distrito
                from usuarios.usuarios u
                inner join usuarios.usuarios_roles ur on u.id = ur.id_usuario
                inner join usuarios.roles r on r.id = ur.id_rol
                inner join usuarios.personas p on u.id_persona = p.id
                left join operativo.departamentos dep on p.id_departamento = dep.id_departamento
                left join operativo.distritos dis on p.id_distrito = dis.id_distrito
                where r.rol like :rol
            """, nativeQuery = true)
    List<UsuarioPersonaDto> buscarRol(@Param("rol") String rol);
}
