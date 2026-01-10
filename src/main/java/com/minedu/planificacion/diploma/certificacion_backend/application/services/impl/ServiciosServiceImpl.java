package com.minedu.planificacion.diploma.certificacion_backend.application.services.impl;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.ServiciosService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.ServiciosModel;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.ServiciosRepository;

@Service
public class ServiciosServiceImpl implements ServiciosService {
    @Autowired
    private ServiciosRepository serviciosRepository;

    @Override
    public List<ServiciosModel> lista() {
        List<Map<String, Object>> listas = serviciosRepository.lista();

        return listas.stream().map(fila -> {
            ServiciosModel servicio = new ServiciosModel();
            servicio.setIdServicio((UUID) fila.get("id_servicio"));
            servicio.setNombreServicio((String) fila.get("nombre_servicio"));
            servicio.setDescripcion((String) fila.get("descripcion"));
            return servicio;
        }).toList();
    }
}
