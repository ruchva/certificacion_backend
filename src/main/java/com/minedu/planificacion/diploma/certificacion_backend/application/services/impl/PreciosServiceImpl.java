package com.minedu.planificacion.diploma.certificacion_backend.application.services.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.PreciosService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.PreciosModel;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.PreciosRepository;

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
            model.setMonedaAbreviatura(((String) fila.get("moneda_abreviatura")).toUpperCase());
            model.setDescripcion((String) fila.get("descripcion"));
            return model;
        }).toList();
    }
}
