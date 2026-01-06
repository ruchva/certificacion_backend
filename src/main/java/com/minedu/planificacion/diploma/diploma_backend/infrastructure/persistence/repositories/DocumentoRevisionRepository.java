package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.EstudianteDocumentoEntity;

/**
 * Repositorio para gestionar documentos
 */
@Repository
public interface DocumentoRevisionRepository extends JpaRepository<EstudianteDocumentoEntity, Long> {

    /**
     * Inserta un nuevo documento
     *
     * @param identificador Identificador único (path completo o ID)
     * @param tipoDocumento Tipo de documento
     * @param filePath      Ruta del archivo en S3
     * @param nombreArchivo Nombre original del archivo
     * @param tipoMime      Tipo MIME del archivo
     * @param estado        Estado del documento (ACTIVO, INACTIVO)
     * @param idUsuario     ID del usuario que carga el documento
     * @param usuarioRol    Rol del usuario
     * @return Número de filas afectadas
     */
    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO operativo.diploma_documentos
            (tipo_documento, nombre_archivo, file_path, tipo_mime, estado, fecha_upload, id_usuario, usuario_rol)
            VALUES (:tipoDocumento, :nombreArchivo, :filePath, :tipoMime, :estado, CURRENT_TIMESTAMP, NULLIF(:idUsuario, 0), :usuarioRol)
            """, nativeQuery = true)
    int insertDocumentoRevision(
            @Param("tipoDocumento") String tipoDocumento,
            @Param("nombreArchivo") String nombreArchivo,
            @Param("filePath") String filePath,
            @Param("tipoMime") String tipoMime,
            @Param("idUsuario") Integer idUsuario,
            @Param("usuarioRol") String usuarioRol,
            @Param("estado") String estado);

    @Modifying
    @Transactional
    @Query(value = """
            UPDATE operativo.diploma_documentos
            SET estado = 'INACTIVO'
            WHERE tipo_documento = :tipoDocumento
              AND file_path = :filePath
              AND (
                (:idUsuario IS NULL OR :idUsuario = 0)
                OR id_usuario = :idUsuario
              )
            """, nativeQuery = true)
    int desactivarDocumentosAnteriores(
            @Param("tipoDocumento") String tipoDocumento,
            @Param("filePath") String filePath,
            @Param("idUsuario") Integer idUsuario);

    /**
     * Actualiza un documento
     *
     * @param identificador Identificador único
     * @param tipoDocumento Tipo de documento
     * @param filePath      Nueva ruta del archivo
     * @param nombreArchivo Nuevo nombre del archivo
     * @param tipoMime      Tipo MIME del archivo
     * @param estado        Estado del documento
     * @param idUsuario     ID del usuario que actualiza
     * @param usuarioRol    Rol del usuario
     * @return Número de filas actualizadas
     */
    @Modifying
    @Transactional
    @Query(value = """
            UPDATE operativo.diploma_documentos
            SET file_path = :filePath,
                nombre_archivo = :nombreArchivo,
                tipo_mime = :tipoMime,
                estado = :estado,
                fecha_actualizacion = CURRENT_TIMESTAMP,
                id_usuario = :idUsuario,
                usuario_rol = :usuarioRol
            WHERE codigo_rude = :identificador
            AND tipo_documento = :tipoDocumento
            AND estado = 'ACTIVO'
            """, nativeQuery = true)
    int updateDocumentoRevision(
            @Param("identificador") String identificador,
            @Param("tipoDocumento") String tipoDocumento,
            @Param("filePath") String filePath,
            @Param("nombreArchivo") String nombreArchivo,
            @Param("tipoMime") String tipoMime,
            @Param("estado") String estado,
            @Param("idUsuario") Integer idUsuario,
            @Param("usuarioRol") String usuarioRol);

    /**
     * Verifica si existe documento de estudiante
     *
     * @param identificador Identificador único
     * @param tipoDocumento Tipo de documento
     * @return Documento si existe, null si no
     */
    @Query(value = """
            SELECT * FROM operativo.diploma_documentos
            WHERE codigo_rude = :identificador
            AND tipo_documento = :tipoDocumento
            AND estado = 'ACTIVO'
            LIMIT 1
            """, nativeQuery = true)
    EstudianteDocumentoEntity findDocumentoRevisionPorTipo(
            @Param("identificador") String identificador,
            @Param("tipoDocumento") String tipoDocumento);

    /**
     * Verifica si existe documento de un usuario
     *
     * @param identificador Identificador único
     * @param tipoDocumento Tipo de documento
     * @return Documento si existe, null si no
     */
    @Query(value = """
            SELECT * FROM operativo.diploma_documentos
            WHERE id_usuario = :idUsuario
            AND tipo_documento = :tipoDocumento
            AND estado = 'ACTIVO'
            AND file_path = :filePath
            LIMIT 1
            """, nativeQuery = true)
    Optional<EstudianteDocumentoEntity> findDocumentoUsuario(
            @Param("idUsuario") Integer idUsuario,
            @Param("tipoDocumento") String tipoDocumento,
            @Param("filePath") String filePath);
}
