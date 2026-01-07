package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.diploma_backend.application.services.SolicitudesService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.SolicitudesModel;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.ReglaCostosRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.SolicitudesRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.TramitesSolicitudesRepository;
import com.minedu.planificacion.diploma.diploma_backend.presentation.requests.CantidadRequest;
import com.minedu.planificacion.diploma.diploma_backend.presentation.requests.SolicitudesRequest;

@Service
public class SolicitudesServiceImpl implements SolicitudesService {
    @Autowired
    private SolicitudesRepository solicitudesRepository;

    @Autowired
    private ReglaCostosRepository reglaCostosRepository;
    
    @Autowired
    private TramitesSolicitudesRepository tramitesSolicitudesRepository;

    @Override
    public SolicitudesModel insertar(SolicitudesRequest solicitudesRequest) {
        Map<String, Object> solicitudRegistro = solicitudesRepository.insertar(solicitudesRequest);

        UUID idSolicitud = (UUID) solicitudRegistro.get("id_solicitud");

        for (CantidadRequest cantidad : solicitudesRequest.getCantidad()) {
            Map<String, Object> idRegla = reglaCostosRepository.buscar(
                    cantidad.getIdServicio(),
                    cantidad.getIdNacionalidadTipo(),
                    cantidad.getIdPrecio());
    
            Integer idReglaCostos = (Integer) idRegla.get("id_regla_costos");
    
            tramitesSolicitudesRepository.insertar((UUID) solicitudRegistro.get("id_solicitud"), idReglaCostos);
        }

        SolicitudesModel solicitud = new SolicitudesModel();
        solicitud.setIdSolicitud((UUID) solicitudRegistro.get("id_solicitud"));
        solicitud.setIdNumeroSolicitud((Integer) solicitudRegistro.get("id_numero_solicitud"));
        solicitud.setNumeroSolicitud((String) solicitudRegistro.get("numero_solicitud"));
        solicitud.setCedulaIdentidad((String) solicitudRegistro.get("cedula_identidad"));
        solicitud.setComplemento((String) solicitudRegistro.get("complemento"));
        // solicitud.setFechaNacimiento(DateHelper.toLocalDate(solicitudRegistro.get("fecha_nacimiento"))); // convertirALocalDate
        solicitud.setNombres((String) solicitudRegistro.get("nombres"));
        solicitud.setPrimerApellido((String) solicitudRegistro.get("primer_apellido"));
        solicitud.setSegundoApellido((String) solicitudRegistro.get("segundo_apellido"));
        solicitud.setCorreoElectronico((String) solicitudRegistro.get("correo_electronico"));
        solicitud.setNumeroSerieDiploma((String) solicitudRegistro.get("numero_serie_diploma"));
        solicitud.setAnioEmisionDiploma((String) solicitudRegistro.get("anio_emision_diploma"));
        solicitud.setDestinoSolicitud((String) solicitudRegistro.get("destino_solicitud"));
        // solicitud.setFechaCreacion(DateHelper.convertirALocalDateTime(solicitudRegistro.get("fecha_creacion")));
        return solicitud;
    }
}
