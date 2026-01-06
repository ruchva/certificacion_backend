package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.InformacionDistritoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.InformacionUnidadEducativaPorRueDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaPorRueDto;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.DepartamentosEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.ViewDistritos;

public interface UbicacionesRepository extends JpaRepository<DepartamentosEntity, Integer> {

    /**
     * Obtiene todos los departamentos ordenados por nombre
     *
     * @return Lista de departamentos
     */
    @Query("SELECT d FROM DepartamentosEntity d ORDER BY d.nombreDepartamento")
    List<DepartamentosEntity> listarDepartamentos();

    /**
     * Obtiene todos los distritos ordenados por nombre
     *
     * @return Lista de todos los distritos
     */
    @Query("SELECT d FROM ViewDistritos d ORDER BY d.nombreDistrito")
    List<ViewDistritos> listarTodosLosDistritos();

    /**
     * Obtiene todos los distritos de un departamento ordenado por nombre
     *
     * @param idDepartamento ID del departamento
     * @return Lista de distritos del departamento
     */
    @Query("SELECT d FROM ViewDistritos d WHERE d.idDepartamento = :idDepartamento ORDER BY d.nombreDistrito")
    List<ViewDistritos> listarDistritosPorDepartamento(@Param("idDepartamento") int idDepartamento);

    /**
     * Obtiene todos los distritos de un departamento con paginación
     *
     * @param idDepartamento ID del departamento
     * @param limite         Límite de registros
     * @param offset         Offset para paginación
     * @return Lista de distritos del departamento
     */
    @Query(value = "SELECT * FROM operativo.distritos d WHERE d.id_departamento = :idDepartamento "
            + "ORDER BY d.nombre_distrito LIMIT :limite OFFSET :offset", nativeQuery = true)
    List<ViewDistritos> listarDistritosPorDepartamentoPaginado(@Param("idDepartamento") Long idDepartamento,
            @Param("limite") int limite,
            @Param("offset") int offset);

    /**
     * Cuenta los distritos de un departamento
     *
     * @param idDepartamento ID del departamento
     * @return Número total de distritos
     */
    @Query("SELECT COUNT(d) FROM ViewDistritos d WHERE d.idDepartamento = :idDepartamento")
    int contarDistritosPorDepartamento(@Param("idDepartamento") Long idDepartamento);

    @Query(value = """
                SELECT ue.cod_ue_id AS rue, ue.desc_ue AS nombre, ue.nombre_departamento as nombre_departamento
                FROM sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ue
                WHERE ue.cod_ue_id = :codigoRue
            """, nativeQuery = true)
    UnidadEducativaPorRueDto buscarInformacionUnidadEducativa(@Param("codigoRue") Integer codigoRue);

    @Query(value = """
                SELECT director_nombre AS nombres, director_primer_apellido AS primer_apellido, director_segundo_apellido AS segundo_apellido
                FROM sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to
                WHERE cod_ue_id = :codigoRue
                LIMIT 1
            """, nativeQuery = true)
    InformacionUnidadEducativaPorRueDto buscarInformacionUnidadEducativaDirector(@Param("codigoRue") Integer codigoRue);

    @Query(value = """
                select dis.nombre_distrito as nombre_distrito,
                dep.nombre_departamento as nombre_departamento,
                dep.sigla as sigla
                from operativo.distritos dis
                inner join operativo.departamentos dep on dis.id_departamento = dep.id_departamento
                where dis.id_distrito = :idDistrito
            """, nativeQuery = true)
    InformacionDistritoDto buscarInformacionDistrito(@Param("idDistrito") Integer idDistrito);
}
