package com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.mappers;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.RezagadosTramitesListaDto;

public class RezagadosTramitesListaRowMapper implements RowMapper<RezagadosTramitesListaDto> {
    @Override
    public RezagadosTramitesListaDto mapRow(ResultSet rs, int rowNum) throws SQLException {
        RezagadosTramitesListaDto dto = new RezagadosTramitesListaDto();
        dto.setIdTramite(rs.getInt("id_tramite"));
        dto.setCodigoRude(rs.getString("codigo_rude"));
        dto.setEstado(rs.getString("estado"));
        dto.setFechaRegistro(rs.getDate("fecha_registro"));
        dto.setFechaLimite(rs.getDate("fecha_limite"));
        dto.setObservacion(rs.getInt("observacion"));
        dto.setIdRevisor(rs.getInt("id_revisor"));
        dto.setTipoTramite(rs.getString("tipo_tramite"));
        dto.setUsuarioRegistro(rs.getString("usuario_registro"));
        dto.setFechaModificacion(rs.getDate("fecha_modificacion"));
        dto.setUsuarioModificacion(rs.getString("usuario_modificacion"));
        dto.setEsRezagado(rs.getBoolean("es_rezagado"));
        dto.setEstadoAnterior(rs.getString("estado_anterior"));
        return dto;
    }
}
