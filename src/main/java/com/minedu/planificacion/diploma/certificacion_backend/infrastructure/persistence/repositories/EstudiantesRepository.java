package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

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

}
