package com.minedu.planificacion.diploma.certificacion_backend.application.services.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.NacionalidadTipoService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.NacionalidadTipoModel;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.NacionalidadRepository;

@Service
public class NacionalidadTipoServiceImpl implements NacionalidadTipoService {
    @Autowired
    private NacionalidadRepository nacionalidadRepository;

    @Override
    public List<NacionalidadTipoModel> listaNacionalidad() {
        List<Map<String, Object>> listas = nacionalidadRepository.lista();

        return listas.stream().map(fila -> {
            NacionalidadTipoModel nacionalidadTipoModel = new NacionalidadTipoModel();
            nacionalidadTipoModel.setIdNacionalidadTipo((Integer) fila.get("id_nacionalidad_tipo"));
            nacionalidadTipoModel.setNacionalidad((String) fila.get("nacionalidad"));
            nacionalidadTipoModel.setDescripcion((String) fila.get("descripcion"));
            return nacionalidadTipoModel;
        }).toList();
    }
}
