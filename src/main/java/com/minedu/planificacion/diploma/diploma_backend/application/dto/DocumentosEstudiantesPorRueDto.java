package com.minedu.planificacion.diploma.diploma_backend.application.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DocumentosEstudiantesPorRueDto {
    private List<ListaDocumentosEstudiantesPorRueDto> lista;
}
