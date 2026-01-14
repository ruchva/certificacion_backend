package com.minedu.planificacion.diploma.certificacion_backend.application.services.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.PreciosService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.PreciosModel;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.PreciosRepository;
import com.minedu.planificacion.diploma.certificacion_backend.presentation.requests.precios.PreciosInsertRequest;

@Service
public class PreciosServiceImpl implements PreciosService {
    @Autowired
    private PreciosRepository preciosRepository;

    @Override
    public List<PreciosModel> listaPrecios() {
        List<Map<String, Object>> listas = preciosRepository.lista();

        return listas.stream().map(fila -> {
            PreciosModel model = new PreciosModel();
            model.setIdPrecio((Long) fila.get("id_precio"));
            model.setNombrePrecio((String) fila.get("nombre_precio"));
            model.setPrecio((BigDecimal) fila.get("precio"));
            model.setMoneda((String) fila.get("moneda"));
            model.setMonedaAbreviatura(((String) fila.get("moneda_abreviatura")));
            model.setDescripcion((String) fila.get("descripcion"));
            model.setEstado((Boolean) fila.get("estado"));
            return model;
        }).toList();
    }

    @Override
    public PreciosModel crear(PreciosInsertRequest request) {

        Map<String, Object> precio = preciosRepository.insert(
                request.getNombrePrecio(), request.getPrecio(), request.getMoneda(), request.getMonedaAbreviatura(),
                request.getDescripcion());

        PreciosModel model = new PreciosModel();
        model.setIdPrecio((Long) precio.get("id_precio"));
        model.setNombrePrecio((String) precio.get("nombre_precio"));
        model.setPrecio((BigDecimal) precio.get("precio"));
        model.setMoneda((String) precio.get("moneda"));
        model.setMonedaAbreviatura(((String) precio.get("moneda_abreviatura")));
        model.setDescripcion((String) precio.get("descripcion"));
        model.setEstado((Boolean) precio.get("estado"));
        return model;
    }

    @Override
    public PreciosModel actualizar(Long idPrecio, PreciosInsertRequest request) {
        Map<String, Object> precio = preciosRepository.update(
            idPrecio,
            request.getNombrePrecio(),
            request.getPrecio(),
            request.getMoneda(),
            request.getMonedaAbreviatura(),
            request.getDescripcion()
        );

        PreciosModel model = new PreciosModel();
        model.setIdPrecio((Long) precio.get("id_precio"));
        model.setNombrePrecio((String) precio.get("nombre_precio"));
        model.setPrecio((BigDecimal) precio.get("precio"));
        model.setMoneda((String) precio.get("moneda"));
        model.setMonedaAbreviatura(((String) precio.get("moneda_abreviatura")));
        model.setDescripcion((String) precio.get("descripcion"));
        model.setEstado((Boolean) precio.get("estado"));
        return model;
    }

    @Override
    public PreciosModel eliminar(Long idPrecio) {
        Map<String, Object> precio = preciosRepository.delete(idPrecio);

        PreciosModel model = new PreciosModel();
        model.setIdPrecio((Long) precio.get("id_precio"));
        model.setNombrePrecio((String) precio.get("nombre_precio"));
        model.setPrecio((BigDecimal) precio.get("precio"));
        model.setMoneda((String) precio.get("moneda"));
        model.setMonedaAbreviatura(((String) precio.get("moneda_abreviatura")));
        model.setDescripcion((String) precio.get("descripcion"));
        model.setEstado((Boolean) precio.get("estado"));
        return model;
    }
}
