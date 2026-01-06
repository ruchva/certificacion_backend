package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers;

import java.sql.Timestamp;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

import org.springframework.jdbc.core.RowMapper;

import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.EstudianteDocumentoEntity;

public class EstudianteDocumentoRowMapper implements RowMapper<EstudianteDocumentoEntity> {
    @Override
    public EstudianteDocumentoEntity mapRow(ResultSet rs, int rowNum) throws SQLException {
        EstudianteDocumentoEntity entity = new EstudianteDocumentoEntity();
        entity.setIdDocumento(rs.getInt("id_documento"));
        entity.setCodigoRude(rs.getString("codigo_rude"));
        entity.setTipoDocumento(rs.getString("tipo_documento"));
        entity.setNombreArchivo(rs.getString("nombre_archivo"));
        entity.setFilePath(rs.getString("file_path"));
        entity.setTipoMime(rs.getString("tipo_mime"));
        entity.setEstado(rs.getString("estado"));
        entity.setFechaUpload(convertTimestamp(rs.getTimestamp("fecha_upload")));
        entity.setFechaActualizacion(convertTimestamp(rs.getTimestamp("fecha_actualizacion")));
        entity.setObservaciones(rs.getString("observaciones"));
        return entity;
    }

    private LocalDateTime convertTimestamp(Timestamp ts) {
        if (ts != null) {
            return ts.toLocalDateTime();
        }
        return null;
    }
}
