package com.minedu.planificacion.diploma.certificacion_backend.application.services.impl;

import java.math.BigInteger;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.SolicitudesService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.SolicitudesModel;
import com.minedu.planificacion.diploma.certificacion_backend.helpers.DateHelper;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.ReglaCostosRepository;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.SolicitudesRepository;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.TramitesSolicitudesRepository;
import com.minedu.planificacion.diploma.certificacion_backend.presentation.requests.CantidadRequest;
import com.minedu.planificacion.diploma.certificacion_backend.presentation.requests.SolicitudesRequest;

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

        for (CantidadRequest cantidad : solicitudesRequest.getCantidad()) {
            Map<String, Object> idRegla = reglaCostosRepository.buscar(
                    cantidad.getIdServicio(),
                    cantidad.getIdNacionalidadTipo(),
                    cantidad.getIdPrecio());
            BigInteger idReglaCostos = new BigInteger(idRegla.get("id_regla_costo").toString());
            tramitesSolicitudesRepository.insertar((UUID) solicitudRegistro.get("id_solicitud"), idReglaCostos);
        }

        SolicitudesModel solicitud = new SolicitudesModel();
        solicitud.setIdSolicitud((UUID) solicitudRegistro.get("id_solicitud"));
        solicitud.setIdNumeroSolicitud(new BigInteger(solicitudRegistro.get("id_numero_solicitud").toString()));
        solicitud.setNumeroSolicitud((String) solicitudRegistro.get("numero_solicitud"));
        solicitud.setCedulaIdentidad((String) solicitudRegistro.get("cedula_identidad"));
        solicitud.setComplemento((String) solicitudRegistro.get("complemento"));
        solicitud.setFechaNacimiento(DateHelper.toLocalDate(solicitudRegistro.get("fecha_nacimiento")));
        solicitud.setNombres((String) solicitudRegistro.get("nombres"));
        solicitud.setPrimerApellido((String) solicitudRegistro.get("primer_apellido"));
        solicitud.setSegundoApellido((String) solicitudRegistro.get("segundo_apellido"));
        solicitud.setCorreoElectronico((String) solicitudRegistro.get("correo_electronico"));
        solicitud.setNumeroSerieDiploma((String) solicitudRegistro.get("numero_serie_diploma"));
        solicitud.setAnioEmisionDiploma((String) solicitudRegistro.get("anio_emision_diploma"));
        // solicitud.setFechaCreacion(DateHelper.toLocalDateTime(solicitudRegistro.get("fecha_creacion")));
        return solicitud;
    }
}
