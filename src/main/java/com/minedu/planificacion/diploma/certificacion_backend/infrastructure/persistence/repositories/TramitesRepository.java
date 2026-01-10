package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.time.LocalDate;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.DepartamentosEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.DiplomaEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.TramitesEntity;

@Repository
public interface TramitesRepository extends JpaRepository<TramitesEntity, Long> {

    // TODO: Yimi Cambiar schema
    @Query(value = """
            select d.*
            from operativo.diplomas d
                join operativo.tramites t on d.id_tramite = t.id_tramite
                join operativo.vw_estudiantes_diploma_documento_6to e on t.codigo_rude = e.codigo_rude
            where e.cedula = :documentoIdentidad
                and e.fecha_nacimiento = :fechaNacimiento
                and d.url_diploma_firmado IS NOT NULL
            """, nativeQuery = true)
    Optional<DiplomaEntity> findByDocumentoFechaNacimientoYCorreo(String documentoIdentidad, LocalDate fechaNacimiento,
            String email);

    @Query(value = """
                select d2.id_departamento, d2.nombre_departamento
                from operativo.distritos d
                    join operativo.departamentos d2 on d.id_departamento = d2.id_departamento
                where d.id_distrito = :idDistrito
            """, nativeQuery = true)
    Optional<DepartamentosEntity> getDepartamentoByDistrito(Long idDistrito);

    @Modifying
    @Transactional
    @Query(value = """
                UPDATE operativo.tramites
                SET estado = 'RZ',
                es_rezagado = true
                WHERE estado IN ('OD', 'TL')
            """, nativeQuery = true)
    int actualizarEstadosODyTL_a_RZ();
}
