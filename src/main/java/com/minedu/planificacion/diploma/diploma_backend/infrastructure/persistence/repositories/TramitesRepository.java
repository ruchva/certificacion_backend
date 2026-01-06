package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.DiplomaForSignatureDto;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.DepartamentosEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.DiplomaEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.TramitesEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection.DiplomaGenerateProjection;

@Repository
public interface TramitesRepository extends JpaRepository<TramitesEntity, Long> {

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
  // el email no se usa en la consulta pero se deja en la firma del metodo para no
  // romper la compatibilidad
  // el email ahora puede ser cualquier destinatario para el envio del diploma
  // firmado

  @Query(value = """
      select distinct d.url_diploma_generado as diplomaGenerado
          ,cast(li.id_lote as bigint) as idLote
          ,t.codigo_rude as codigoRude
      from operativo.diplomas d
          join operativo.lotes_impresion li on d.lote_impresion = li.id_lote
          join sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ue on ue.cod_distrito = li.id_distrito
          join operativo.tramites t on t.id_tramite = d.id_tramite
      where ue.cod_distrito = :idDistrito
      """, nativeQuery = true)
  List<DiplomaForSignatureDto> findDiplomasByDistrito(Long idDistrito);

  @Query(value = """
          select d.url_diploma_generado as diplomaGenerado
              ,cast(li.id_lote as bigint) as idLote
          from operativo.diplomas d
              join operativo.lotes_impresion li on d.lote_impresion = li.id_lote
              join operativo.tramites t on d.id_tramite = t.id_tramite
          where t.codigo_rude = :codigoRude
      """, nativeQuery = true)
  List<DiplomaForSignatureDto> findDiplomasByCodigoRude(String codigoRude);

  @Query(value = """
          select d2.id_departamento, d2.nombre_departamento
          from operativo.distritos d
              join operativo.departamentos d2 on d.id_departamento = d2.id_departamento
          where d.id_distrito = :idDistrito
      """, nativeQuery = true)
  Optional<DepartamentosEntity> getDepartamentoByDistrito(Long idDistrito);

  @Query(value = """
      select (select serie from operativo.next_serie_secuencias(ue.departamento_abreviacion, cast(extract(year from now()) as smallint))) as serie
          , ue.nombre_departamento as departamento
          , ue.cod_distrito as distrito
          , ue.cod_ue_id as codigoRue
          , e.paralelo as paralelo
          , e.codigo_rude as codigoRude
          , case when t.tipo_tramite ='1' then 'Humanidades' else 'Otro' end as especialidad
          , e.nombre ||' '|| e.ap_paterno ||' '|| e.ap_materno as nombreCompleto
          , e.localidad as lugarNacimiento
          , to_char(e.fecha_nacimiento, 'DD Mon YYYY') as fechaNacimiento
          , ue.nombre_departamento  as ciudadEmision
          , to_char(now(), 'DD') as diaEmision
          , to_char(now(), 'TMMonth')||' '||to_char(now(), 'YYYY') as mesAnioEmision
          , '' as codigoBarras2
          , (select p1.nombres ||' '|| p1.primer_apellido ||' '|| p1.segundo_apellido
      from usuarios.roles r1
      	join usuarios.usuarios_roles ur1 on ur1.id_rol = r1.id
      	join usuarios.usuarios u1 on ur1.id_usuario = u1.id
      	join usuarios.personas p1 on u1.id_persona = p1.id
      where u1._estado ='ACTIVO'
      	and r1._estado ='ACTIVO'
      	and r1.id =38
      	and p1.id_departamento =ue.id_departamento
      order by p1.id desc limit 1 ) as firma1
              , 'Director Departamental' as cargo1
              , t.id_tramite as idTramite
              , (select file_path from operativo.diploma_documentos ed
                  where ed.tipo_documento ='FOTOGRAFIA' and ed.codigo_rude =e.codigo_rude) as fotoPath
          from operativo.tramites t
              join operativo.vw_estudiantes_diploma_documento_6to e on e.codigo_rude = t.codigo_rude AND e.estado_matricula = 'PROMOVIDO'
                AND e.archivo_declaracion_jurada_estado AND e.archivo_declaracion_jurada_firmada_estado
              join sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ue on ue.cod_ue_id = e.cod_ue_id
          where t.tipo_tramite = '1'
              and e.codigo_rude =:codigoRude
      """, nativeQuery = true)
  List<DiplomaGenerateProjection> findByCodigoRude(String codigoRude);

  @Query(value = """
      select (select serie from operativo.next_serie_secuencias(ue.departamento_abreviacion, cast(extract(year from now()) as smallint))) as serie
          , ue.nombre_departamento as departamento
          , ue.cod_distrito as distrito
          , ue.cod_ue_id as codigoRue
          , e.paralelo as paralelo
          , e.codigo_rude as codigoRude
          , case when t.tipo_tramite ='1' then 'Humanidades' else 'Otro' end as especialidad
          , e.nombre ||' '|| e.ap_paterno ||' '|| e.ap_materno as nombreCompleto
          , e.localidad as lugarNacimiento
          , to_char(e.fecha_nacimiento, 'DD Mon YYYY') as fechaNacimiento
          , ue.nombre_departamento  as ciudadEmision
          , to_char(now(), 'DD') as diaEmision
          , to_char(now(), 'TMMonth')||' '||to_char(now(), 'YYYY') as mesAnioEmision
          , '' as codigoBarras2
          , (select p1.nombres ||' '|| p1.primer_apellido ||' '|| p1.segundo_apellido
      from usuarios.roles r1
      	join usuarios.usuarios_roles ur1 on ur1.id_rol = r1.id
      	join usuarios.usuarios u1 on ur1.id_usuario = u1.id
      	join usuarios.personas p1 on u1.id_persona = p1.id
      where u1._estado ='ACTIVO'
      	and r1._estado ='ACTIVO'
      	and r1.id =38
      	and p1.id_departamento =ue.id_departamento
      order by p1.id desc limit 1 ) as firma1
              , 'Director Departamental' as cargo1
              , t.id_tramite as idTramite
              , (select file_path from operativo.diploma_documentos ed
                  where ed.tipo_documento ='FOTOGRAFIA' and ed.codigo_rude =e.codigo_rude) as fotoPath
          from operativo.tramites t
              join operativo.vw_estudiantes_diploma_documento_6to e on e.codigo_rude = t.codigo_rude AND e.estado_matricula = 'PROMOVIDO'
                AND e.archivo_declaracion_jurada_estado AND e.archivo_declaracion_jurada_firmada_estado
              join sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ue on ue.cod_ue_id = e.cod_ue_id
          where t.tipo_tramite = '1'
              and ue.cod_ue_id =:codigoSieUE
      """, nativeQuery = true)
  List<DiplomaGenerateProjection> findByCodigoSieUE(Long codigoSieUE);

  @Query(value = """
      select (select serie from operativo.next_serie_secuencias(ue.departamento_abreviacion, cast(extract(year from now()) as smallint))) as serie
          , ue.nombre_departamento as departamento
          , ue.cod_distrito as distrito
          , ue.cod_ue_id as codigoRue
          , e.paralelo as paralelo
          , e.codigo_rude as codigoRude
          , case when t.tipo_tramite ='1' then 'Humanidades' else 'Otro' end as especialidad
          , e.nombre ||' '|| e.ap_paterno ||' '|| e.ap_materno as nombreCompleto
          , e.localidad as lugarNacimiento
          , to_char(e.fecha_nacimiento, 'DD Mon YYYY') as fechaNacimiento
          , ue.nombre_departamento  as ciudadEmision
          , to_char(now(), 'DD') as diaEmision
          , to_char(now(), 'TMMonth')||' '||to_char(now(), 'YYYY') as mesAnioEmision
          , '' as codigoBarras2
          , (select p1.nombres ||' '|| p1.primer_apellido ||' '|| p1.segundo_apellido
      from usuarios.roles r1
      	join usuarios.usuarios_roles ur1 on ur1.id_rol = r1.id
      	join usuarios.usuarios u1 on ur1.id_usuario = u1.id
      	join usuarios.personas p1 on u1.id_persona = p1.id
      where u1._estado ='ACTIVO'
      	and r1._estado ='ACTIVO'
      	and r1.id =38
      	and p1.id_departamento =ue.id_departamento
      order by p1.id desc limit 1 ) as firma1
              , 'Director Departamental' as cargo1
              , t.id_tramite as idTramite
              , (select file_path from operativo.diploma_documentos ed
                  where ed.tipo_documento ='FOTOGRAFIA' and ed.codigo_rude =e.codigo_rude) as fotoPath
          from operativo.tramites t
              join operativo.vw_estudiantes_diploma_documento_6to e on e.codigo_rude = t.codigo_rude AND e.estado_matricula = 'PROMOVIDO'
                AND e.archivo_declaracion_jurada_estado AND e.archivo_declaracion_jurada_firmada_estado
              join sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ue on ue.cod_ue_id = e.cod_ue_id
          where t.tipo_tramite = '1'
              and ue.cod_ue_id =:codigoSieUE
              and e.paralelo =:paralelo
      """, nativeQuery = true)
  List<DiplomaGenerateProjection> findByCodigoSieUEParalelo(Long codigoSieUE, String paralelo);

  @Query(value = """
      select (select serie from operativo.next_serie_secuencias(ue.departamento_abreviacion, cast(extract(year from now()) as smallint))) as serie
          , ue.nombre_departamento as departamento
          , ue.cod_distrito as distrito
          , ue.cod_ue_id as codigoRue
          , e.paralelo as paralelo
          , e.codigo_rude as codigoRude
          , case when t.tipo_tramite ='1' then 'Humanidades' else 'Otro' end as especialidad
          , e.nombre ||' '|| e.ap_paterno ||' '|| e.ap_materno as nombreCompleto
          , e.localidad as lugarNacimiento
          , to_char(e.fecha_nacimiento, 'DD Mon YYYY') as fechaNacimiento
          , ue.nombre_departamento  as ciudadEmision
          , to_char(now(), 'DD') as diaEmision
          , to_char(now(), 'TMMonth')||' '||to_char(now(), 'YYYY') as mesAnioEmision
          , '' as codigoBarras2
          , (select p1.nombres ||' '|| p1.primer_apellido ||' '|| p1.segundo_apellido
      from usuarios.roles r1
      	join usuarios.usuarios_roles ur1 on ur1.id_rol = r1.id
      	join usuarios.usuarios u1 on ur1.id_usuario = u1.id
      	join usuarios.personas p1 on u1.id_persona = p1.id
      where u1._estado ='ACTIVO'
      	and r1._estado ='ACTIVO'
      	and r1.id =38
      	and p1.id_departamento =ue.id_departamento
      order by p1.id desc limit 1 ) as firma1
              , 'Director Departamental' as cargo1
              , t.id_tramite as idTramite
              , (select file_path from operativo.diploma_documentos ed
                  where ed.tipo_documento ='FOTOGRAFIA' and ed.codigo_rude =e.codigo_rude) as fotoPath
          from operativo.tramites t
              join operativo.vw_estudiantes_diploma_documento_6to e on e.codigo_rude = t.codigo_rude AND e.estado_matricula = 'PROMOVIDO'
                AND e.archivo_declaracion_jurada_estado AND e.archivo_declaracion_jurada_firmada_estado
              join sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ue on ue.cod_ue_id = e.cod_ue_id
          where t.tipo_tramite = '1'
              and ue.cod_distrito =:distrito
      """, nativeQuery = true)
  List<DiplomaGenerateProjection> findByDistrito(Long distrito);

  @Query(value = """
      select (select serie from operativo.next_serie_secuencias(ue.departamento_abreviacion, cast(extract(year from now()) as smallint))) as serie
          , ue.nombre_departamento as departamento
          , ue.cod_distrito as distrito
          , ue.cod_ue_id as codigoRue
          , e.paralelo as paralelo
          , e.codigo_rude as codigoRude
          , case when t.tipo_tramite ='1' then 'Humanidades' else 'Otro' end as especialidad
          , e.nombre ||' '|| e.ap_paterno ||' '|| e.ap_materno as nombreCompleto
          , e.localidad as lugarNacimiento
          , to_char(e.fecha_nacimiento, 'DD Mon YYYY') as fechaNacimiento
          , ue.nombre_departamento  as ciudadEmision
          , to_char(now(), 'DD') as diaEmision
          , to_char(now(), 'TMMonth')||' '||to_char(now(), 'YYYY') as mesAnioEmision
          , '' as codigoBarras2
          , (select p1.nombres ||' '|| p1.primer_apellido ||' '|| p1.segundo_apellido
      from usuarios.roles r1
      	join usuarios.usuarios_roles ur1 on ur1.id_rol = r1.id
      	join usuarios.usuarios u1 on ur1.id_usuario = u1.id
      	join usuarios.personas p1 on u1.id_persona = p1.id
      where u1._estado ='ACTIVO'
      	and r1._estado ='ACTIVO'
      	and r1.id =38
      	and p1.id_departamento =ue.id_departamento
      order by p1.id desc limit 1 ) as firma1
              , 'Director Departamental' as cargo1
              , t.id_tramite as idTramite
              , (select file_path from operativo.diploma_documentos ed
                  where ed.tipo_documento ='FOTOGRAFIA' and ed.codigo_rude =e.codigo_rude) as fotoPath
          from operativo.tramites t
              join operativo.vw_estudiantes_diploma_documento_6to e on e.codigo_rude = t.codigo_rude AND e.estado_matricula = 'PROMOVIDO'
                AND e.archivo_declaracion_jurada_estado AND e.archivo_declaracion_jurada_firmada_estado
              join sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ue on ue.cod_ue_id = e.cod_ue_id
          where t.tipo_tramite = '1'
              and ue.cod_distrito =:distrito
              and ue.cod_ue_id =:codigoSieUE
      """, nativeQuery = true)
  List<DiplomaGenerateProjection> findByDistritoCodigoSieUE(Long distrito, Long codigoSieUE);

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
