package com.minedu.planificacion.diploma.certificacion_backend.application.services.impl;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.SolicitudesService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.SolicitudesModel;
import com.minedu.planificacion.diploma.certificacion_backend.helpers.DateHelper;
import com.minedu.planificacion.diploma.certificacion_backend.helpers.GeneradorCodigo;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.ReglaCostosRepository;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.SolicitudesRepository;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.SolicitudesServiciosListaRepository;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.SolicitudesVerificacionRepository;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.TramitesSolicitudesRepository;
import com.minedu.planificacion.diploma.certificacion_backend.presentation.requests.CantidadRequest;
import com.minedu.planificacion.diploma.certificacion_backend.presentation.requests.SolicitudesRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SolicitudesServiceImpl implements SolicitudesService {
    private final SolicitudesRepository solicitudesRepository;
    private final ReglaCostosRepository reglaCostosRepository;
    private final TramitesSolicitudesRepository tramitesSolicitudesRepository;
    private final SolicitudesVerificacionRepository solicitudesVerificacionRepository;
    private final SolicitudesServiciosListaRepository solicitudesServiciosListaRepository;

    @Override
    public SolicitudesModel insertar(SolicitudesRequest solicitudesRequest) {
        Boolean resutlado = solicitudesVerificacionRepository.verificar(
            solicitudesRequest.getCedulaIdentidad(),
            solicitudesRequest.getFechaNacimiento(),
            solicitudesRequest.getNombres(),
            solicitudesRequest.getPrimerApellido(),
            solicitudesRequest.getSegundoApellido(),
            solicitudesRequest.getAnioEmisionDiploma()
        );

        if (!resutlado) {
            throw new RuntimeException("Los datos ingresados no coinciden con nuestros registros.");
        }

        Map<String, Object> busqueda = solicitudesVerificacionRepository.buscar(
            solicitudesRequest.getCedulaIdentidad(),
            solicitudesRequest.getFechaNacimiento(),
            solicitudesRequest.getNombres(),
            solicitudesRequest.getPrimerApellido(),
            solicitudesRequest.getSegundoApellido(),
            solicitudesRequest.getAnioEmisionDiploma()
        );

        System.out.println(busqueda.get("codigo_departamento"));

        Map<String, Object> solicitudRegistro = solicitudesRepository.insertar(solicitudesRequest, GeneradorCodigo.generarCodigo(9));
        String codigoTramite = GeneradorCodigo.generarCodigo(9);

        for (CantidadRequest cantidad : solicitudesRequest.getCantidad()) {
            Map<String, Object> idRegla = reglaCostosRepository.buscar(
                cantidad.getIdServicio(),
                cantidad.getIdNacionalidadTipo(),
                cantidad.getIdPrecio()
            );

            BigInteger idReglaCostos = new BigInteger(idRegla.get("id_regla_costo").toString());

            tramitesSolicitudesRepository.insertar(
                (UUID) solicitudRegistro.get("id_solicitud"),
                idReglaCostos,
                codigoTramite
            );
        }

        List<Map<String, Object>> listaRegistro = solicitudesServiciosListaRepository.buscar(codigoTramite);

        SolicitudesModel solicitud = new SolicitudesModel();
        solicitud.setIdSolicitud((UUID) solicitudRegistro.get("id_solicitud"));
        solicitud.setIdNumeroSolicitud(new BigInteger(solicitudRegistro.get("id_numero_solicitud").toString()));
        solicitud.setCodigoSolicitud((String) solicitudRegistro.get("codigo_solicitud"));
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
        solicitud.setListaRegistro(listaRegistro);
        return solicitud;
    }

    @Override
    public SolicitudesModel verSolicitud(String codigoSolicitud) {
        Map<String, Object> solicitudRegistro = solicitudesServiciosListaRepository.verInformacionSolicitud(codigoSolicitud);

        List<Map<String, Object>> listaRegistro = solicitudesServiciosListaRepository.buscarCodigoSolicitud(codigoSolicitud);

        SolicitudesModel solicitud = new SolicitudesModel();
        solicitud.setIdSolicitud((UUID) solicitudRegistro.get("id_solicitud"));
        solicitud.setIdNumeroSolicitud(new BigInteger(solicitudRegistro.get("id_numero_solicitud").toString()));
        solicitud.setCodigoSolicitud((String) solicitudRegistro.get("codigo_solicitud"));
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
        solicitud.setListaRegistro(listaRegistro);
        return solicitud;
    }
}
