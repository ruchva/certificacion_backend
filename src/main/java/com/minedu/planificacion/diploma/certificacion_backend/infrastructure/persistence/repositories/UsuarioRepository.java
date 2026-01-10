package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.certificacion_backend.application.dto.UsuarioInformacionDto;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.UsuarioEntity;

import jakarta.transaction.Transactional;

@Repository
public interface UsuarioRepository extends JpaRepository<UsuarioEntity, Long> {

	@Query("""
			SELECT u FROM UsuarioEntity u
			LEFT JOIN FETCH u.persona
			LEFT JOIN FETCH u.usuarioRoles ur
			LEFT JOIN FETCH ur.rol
			WHERE u.usuario = :usuario and u.estado = 'ACTIVO' and ur.estado = 'ACTIVO'
			""")
	Optional<UsuarioEntity> findByUsuario(String usuario);

	@Query("SELECT DISTINCT u FROM UsuarioEntity u " +
			"LEFT JOIN FETCH u.persona " +
			"LEFT JOIN FETCH u.usuarioRoles ur " +
			"LEFT JOIN FETCH ur.rol")
	List<UsuarioEntity> findAllWithDetails();

	@Query("SELECT u FROM UsuarioEntity u " +
			"LEFT JOIN FETCH u.persona " +
			"LEFT JOIN FETCH u.usuarioRoles ur " +
			"LEFT JOIN FETCH ur.rol where u.estado = 'ACTIVO'")
	List<UsuarioEntity> findAllUsuariosActivos();

	@Query("SELECT u FROM UsuarioEntity u " +
			"LEFT JOIN FETCH u.persona p " +
			"WHERE p.nroDocumento = :cedula")
	Optional<UsuarioEntity> findUsuarioByCI(String cedula);

	@Query("SELECT u FROM UsuarioEntity u " +
			"WHERE u.correoElectronico = :email")
	Optional<UsuarioEntity> findUsuarioByEmail(String email);

	@Query("SELECT u FROM UsuarioEntity u WHERE u.usuario = :usuario")
	Optional<UsuarioEntity> findByUsuarioSimple(@Param("usuario") String usuario);

	@Modifying
	@Transactional
	@Query("UPDATE UsuarioEntity u SET u.intentos = :intentos, u.fechaBloqueo = :fechaBloqueo WHERE u.usuario = :usuario")
	int updateIntentosAndBloqueo(@Param("usuario") String usuario, @Param("intentos") Integer intentos,
			@Param("fechaBloqueo") Timestamp fechaBloqueo);

	@Modifying
	@Transactional
	@Query("UPDATE UsuarioEntity u SET u.intentos = 0, u.fechaBloqueo = null WHERE u.usuario = :usuario")
	int resetIntentos(@Param("usuario") String usuario);

	@Query(value = """
				select DISTINCT
				u.id_persona as id_persona,
				u.usuario as usuario,
				r.nombre as rol_nombre,
				ueupp.director_nombre as nombres,
				ueupp.director_primer_apellido as primer_apellido,
				ueupp.director_segundo_apellido as segundo_apellido,
				ueupp.nombre_departamento as nombre_departamento,
				dis.nombre_distrito as nombre_distrito
				from usuarios.usuarios u
				inner join usuarios.usuarios_roles ur on u.id = ur.id_usuario
				inner join usuarios.roles r on ur.id_rol = r.id
				inner join sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ueupp on u.id = ueupp.usuario_id
				inner join operativo.distritos dis on ueupp.cod_distrito = dis.id_distrito
				where u.usuario = :usuario and u._estado = 'ACTIVO' and ur._estado = 'ACTIVO' and r.id = :idRolActivo
			""", nativeQuery = true)
	UsuarioInformacionDto buscarInformacionUsuario(@Param("usuario") String usuario,
			@Param("idRolActivo") Long idRolActivo);
}
