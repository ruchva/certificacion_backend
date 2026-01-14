package com.minedu.planificacion.diploma.certificacion_backend.application.services;

import java.util.List;

import com.minedu.planificacion.diploma.certificacion_backend.domain.models.PreciosModel;
import com.minedu.planificacion.diploma.certificacion_backend.presentation.requests.precios.PreciosInsertRequest;

public interface PreciosService {
    List<PreciosModel> listaPrecios();
    PreciosModel crear(PreciosInsertRequest request);
    PreciosModel actualizar(Long id, PreciosInsertRequest request);
    PreciosModel eliminar(Long idPrecio);
}
