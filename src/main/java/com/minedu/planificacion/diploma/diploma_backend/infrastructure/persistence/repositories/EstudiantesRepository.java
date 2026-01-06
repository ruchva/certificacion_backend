package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.List;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.DirectorProjection;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.EstudianteDocumentoEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.DirectorProjectionRowMapper;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.EstudianteDocumentoRowMapper;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers.InformacionEstudianteProjectionRowMapper;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection.InformacionEstudianteProjection;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class EstudiantesRepository {

  private static final String PARAM_CODIGO_RUDE = "codigoRude";
  private static final String PARAM_TIPO_DOCUMENTO = "tipoDocumento";

  private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

  public EstudiantesRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
    this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
  }

  public EstudianteDocumentoEntity findDocumentoPorTipo(String codigoRude, String tipoDocumento) {

        log.debug("Preparando Query findDocumentoPorTipo codigoRude={} y tipoDocumento={}", codigoRude,
                tipoDocumento);
        String sql = """
                SELECT *
                FROM operativo.diploma_documentos d
                WHERE d.codigo_rude = :codigoRude
                AND d.tipo_documento = :tipoDocumento
                AND d.estado = 'ACTIVO'
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue(PARAM_CODIGO_RUDE, codigoRude)
                .addValue(PARAM_TIPO_DOCUMENTO, tipoDocumento);

    try {
      return namedParameterJdbcTemplate.queryForObject(sql, params,
          new EstudianteDocumentoRowMapper());
    } catch (EmptyResultDataAccessException e) {
      log.debug("Documento no encontrado para codigoRude={} y tipoDocumento={}", codigoRude,
          tipoDocumento);
      return null;
    }
  }

    public InformacionEstudianteProjection findEstudiantePorCodigoRude(String codigoRude) {
        String sql = """
                SELECT distinct codigo_rude,
                        cod_ue_id AS codigo_rue,
                        ap_paterno,
                        ap_materno,
                        nombre,
                        fecha_nacimiento,
                        genero,
                        cedula,
                        expedido_id,
                        dni,
                        paralelo,
                        estado_proceso,
                        estado_matricula,
                        provincia,
                        localidad,
                        pais,
                        nombre_departamento as lugar_nacimiento,
                        codigo_departamento,
                        nombre_distrito,
                        codigo_distrito,
                        archivo_foto_digital_estado,
                        archivo_foto_digital,
                        archivo_declaracion_jurada_estado,
                        archivo_declaracion_jurada,
                        archivo_declaracion_jurada_firmada_estado,
                        archivo_declaracion_jurada_firmada,
                        id_tramite,
                        estado_tramite,
                        nombre_departamento_ue as nombre_departamento,
                        empareja_sereci as contrastacion_sereci,
                        nombre_unidad_educativa as nombre_unidad_educativa,
                        gestion as gestion
                FROM operativo.vw_estudiantes_diploma_documento_6to
                WHERE codigo_rude = :codigoRude
                        AND (estado_matricula = 'EFECTIVO' OR estado_matricula ILIKE 'PROMOVIDO%')
                """;
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue(PARAM_CODIGO_RUDE, codigoRude);

    return namedParameterJdbcTemplate.queryForObject(sql, params,
        new InformacionEstudianteProjectionRowMapper());
  }

  /**
   * Inserta un nuevo documento para un estudiante
   *
   * @param codigoRude
   * @param tipoDocumento
   * @param filePath
   * @param nombreArchivo
   * @param tipoMime
   * @param estado
   * @return
   */
  @Modifying
  @Transactional
  public int insertDocumento(String codigoRude,
      String tipoDocumento,
      String filePath,
      String nombreArchivo,
      String tipoMime,
      String estado) {
    String sql = """
        INSERT INTO operativo.diploma_documentos
        (codigo_rude, tipo_documento, nombre_archivo, file_path, tipo_mime, estado, fecha_upload)
        VALUES (:codigoRude, :tipoDocumento, :nombreArchivo, :filePath, :tipoMime, :estado, CURRENT_TIMESTAMP)
        """;
    MapSqlParameterSource params = new MapSqlParameterSource()
        .addValue(PARAM_CODIGO_RUDE, codigoRude)
        .addValue(PARAM_TIPO_DOCUMENTO, tipoDocumento)
        .addValue("filePath", filePath)
        .addValue("nombreArchivo", nombreArchivo)
        .addValue("tipoMime", tipoMime)
        .addValue("estado", estado);
    return namedParameterJdbcTemplate.update(sql, params);
  }

  /**
   * Actualiza un documento para un estudiante
   *
   * @param codigoRude
   * @param tipoDocumento
   * @param filePath
   * @param nombreArchivo
   * @param tipoMime
   * @param estado
   * @return
   */
  @Modifying
  @Transactional
  public int updateDocumento(String codigoRude,
      String tipoDocumento,
      String filePath,
      String nombreArchivo,
      String tipoMime,
      String estado) {
    String sql = """
        UPDATE operativo.diploma_documentos
        SET file_path = :filePath,
            nombre_archivo = :nombreArchivo,
            tipo_mime = :tipoMime,
            estado = :estado,
            fecha_actualizacion = CURRENT_TIMESTAMP
        WHERE codigo_rude = :codigoRude
        AND tipo_documento = :tipoDocumento
        AND estado = 'ACTIVO'
        """;
    MapSqlParameterSource params = new MapSqlParameterSource()
        .addValue(PARAM_CODIGO_RUDE, codigoRude)
        .addValue(PARAM_TIPO_DOCUMENTO, tipoDocumento)
        .addValue("filePath", filePath)
        .addValue("nombreArchivo", nombreArchivo)
        .addValue("tipoMime", tipoMime)
        .addValue("estado", estado);
    return namedParameterJdbcTemplate.update(sql, params);
  }

  /**
   * Obtiene todos los códigos RUDE de estudiantes de un paralelo específico
   *
   * @param codigoRue Código RUE de la unidad educativa
   * @param paralelo  Paralelo (A, B, C, etc.)
   * @return Lista de códigos RUDE
   */
  public List<String> findCodigosRudeByParalelo(int codigoRue, String paralelo) {
    String sql = """
        SELECT e.codigo_rude
        FROM sie_fdw.vw_datos_estudiantes_6to e
        WHERE e.cod_ue_id = :codigoRue
        AND e.paralelo = :paralelo
        ORDER BY e.paterno, e.materno, e.nombre
        """;
    MapSqlParameterSource params = new MapSqlParameterSource()
        .addValue("codigoRue", codigoRue)
        .addValue("paralelo", paralelo);
    return namedParameterJdbcTemplate.queryForList(sql, params, String.class);
  }

  /**
   * Obtiene quien es el director de la unidad educativa al que pertenece el
   * estudiante con el código RUDE proporcionado
   *
   * @param codigoRude Código Rude del estudiante
   * @return Detalle
   */
  public DirectorProjection findDirectorByCodigoRude(String codigoRude) {
    String sql = """
        SELECT ue.usuario_id AS id, ue.director_correo AS correo
        FROM sie_fdw.vw_unidades_educativas_usuario_persona_paralelos_6to ue
        INNER JOIN sie_fdw.vw_datos_estudiantes_6to e ON ue.cod_ue_id = e.cod_ue_id
        WHERE e.codigo_rude= :codigoRude
        LIMIT 1
        """;
    MapSqlParameterSource params = new MapSqlParameterSource()
        .addValue(PARAM_CODIGO_RUDE, codigoRude);
    return namedParameterJdbcTemplate.queryForObject(sql, params, new DirectorProjectionRowMapper());
  }
}
