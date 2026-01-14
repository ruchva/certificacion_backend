package com.minedu.planificacion.diploma.certificacion_backend.application.services.impl;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.BandejaService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.BandejaModel;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.BandejaRepository;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.RolesRepository;
import com.minedu.planificacion.diploma.certificacion_backend.shared.AuthUtil;

@Service
public class BandejaServieImpl implements BandejaService {
    @Autowired
    private BandejaRepository bandejaRepository;

    @Autowired
    private RolesRepository rolesRepository;

    @Override
    public List<BandejaModel> lista() {
        String rol = AuthUtil.getRol();

        Long idEstadoTramite = null;

        switch (rol) {
            case "TECLEG":
                idEstadoTramite = (Long) rolesRepository.findByRol("TECLEG").get("id");
                break;

            case "JASDDE":
                idEstadoTramite = (Long) rolesRepository.findByRol("JASDDE").get("id");
                break;

            case "DDE":
                idEstadoTramite = (Long) rolesRepository.findByRol("DDE").get("id");
                break;

            default:
                 idEstadoTramite = (Long) rolesRepository.findByRol("TECLEG").get("id");
                break;
        }

        List<Map<String, Object>> lista = bandejaRepository.bandeja(idEstadoTramite);

        List<BandejaModel> respons = lista.stream().map(item -> {
            BandejaModel model = new BandejaModel();
            model.setIdSolicitud((UUID) item.get("id_solicitud"));
            model.setIdNumeroSolicitud((Long) item.get("id_numero_solicitud"));
            model.setNumeroSolicitud((String) item.get("numero_solicitud"));
            model.setCodigoSolicitud((String) item.get("codigo_solicitud"));
            model.setCedulaIdentidad((String) item.get("cedula_identidad"));
            model.setComplemento((String) item.get("complemento"));
            // model.setFechaNacimiento((LocalDate) item.get("fecha_nacimiento"));
            model.setNombres((String) item.get("nombres"));
            model.setPrimerApellido((String) item.get("primer_apellido"));
            model.setSegundoApellido((String) item.get("segundo_apellido"));
            model.setCorreoElectronico((String) item.get("correo_electronico"));
            model.setCelular((String) item.get("celular"));
            model.setNumeroSerieDiploma((String) item.get("numero_serie_diploma"));
            // model.setAnioEmisionDiploma((Integer) item.get("anio_emision_diploma"));
            // model.setTramitesTotal(((Integer) item.get("tramites_total")));
            return model;
        }).toList();

        return respons;
    }
}
