package com.minedu.planificacion.diploma.certificacion_backend.application.services.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minedu.planificacion.diploma.certificacion_backend.application.dto.PermisoModuloTypeDto;
import com.minedu.planificacion.diploma.certificacion_backend.application.dto.PoliticasTypeDto;
import com.minedu.planificacion.diploma.certificacion_backend.application.dto.PropiedadesModuloDto;
import com.minedu.planificacion.diploma.certificacion_backend.application.dto.SubModuloTypeDto;
import com.minedu.planificacion.diploma.certificacion_backend.application.services.ModuloService;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.CasbinRuleEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities.ModuloEntity;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.CasbinRuleRepository;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.ModuloRepository;

@Service
public class ModuloServiceImpl implements ModuloService {

    private static final Logger log = LoggerFactory.getLogger(ModuloServiceImpl.class);

    private ModuloRepository moduloRepository;
    private CasbinRuleRepository casbinRuleRepository;

    public ModuloServiceImpl(ModuloRepository moduloRepository,
            CasbinRuleRepository casbinRuleRepository) {
        this.moduloRepository = moduloRepository;
        this.casbinRuleRepository = casbinRuleRepository;
    }

    /**
     * Obtiene los permisos de módulos y submódulos filtrados por rol.
     *
     * @param rol El rol del usuario para filtrar los permisos.
     * @return Lista de permisos de módulos y submódulos.
     */
    public List<PermisoModuloTypeDto> obtenerModulosSubmodulos(String rol) {
        // 1. Obtener todas las políticas del contexto "frontend"
        // (getFilteredPolicy(3, 'frontend') del NestJS parece que jala de la BD)
        // List<List<String>> politicasRaw = enforcer.getFilteredPolicy(3,
        // "frontend");//naquewer casbin del policy.csv en esta parte
        List<CasbinRuleEntity> rules = casbinRuleRepository.findByV3("frontend");
        List<List<String>> politicasRaw = rules.stream()
                .map(rule -> Arrays.asList(rule.getV0(), rule.getV1(), rule.getV2(), rule.getV3()))
                .toList();
        // 2. Mapear las políticas a una lista de objetos Politica
        Stream<PoliticasTypeDto> politicasStream = politicasRaw.stream()
                .map(p -> {
                    PoliticasTypeDto politica = new PoliticasTypeDto();
                    politica.setSujeto(p.get(0)); // v0
                    politica.setObjeto(p.get(1)); // v1
                    politica.setAccion(p.get(2)); // v2
                    politica.setApp(p.get(3)); // v3
                    return politica;
                });
        // 3. Filtrar las políticas para el rol específico
        List<String> urlsPermitidas = politicasStream
                .filter(politica -> politica.getSujeto().equals(rol))
                .map(PoliticasTypeDto::getObjeto)
                .toList();
        // 4. Obtener todos los módulos de la base de datos con sus hijos
        List<ModuloEntity> modulos = moduloRepository.findAllWithHijos();
        // 5. Mapear y filtrar los módulos para la salida JSON
        final ObjectMapper objectMapper = new ObjectMapper();
        return modulos.stream().map(modulo -> {
            PropiedadesModuloDto propiedadesModDto = null;
            // a) Obtiene los submódulos (hijos) y los mapea a SubModuloTypeDto
            List<SubModuloTypeDto> subModulosFiltrados = new ArrayList<>(
                    modulo.getHijos().stream()
                            .filter(hijo -> urlsPermitidas.contains(hijo.getUrl()))
                            .map(hijo -> {
                                PropiedadesModuloDto propiedadesDto = null;
                                try {
                                    String jsonString = hijo.getPropiedades();
                                    if (jsonString != null && !jsonString.isEmpty()) {
                                        propiedadesDto = objectMapper.readValue(jsonString, PropiedadesModuloDto.class);
                                    }
                                } catch (JsonProcessingException e) {
                                    log.error("Error al deserializar propiedades del submódulo con ID {}", hijo.getId(),
                                            e);
                                }
                                return new SubModuloTypeDto(
                                        hijo.getId(),
                                        hijo.getEstado().toString(),
                                        hijo.getLabel(),
                                        hijo.getUrl(),
                                        hijo.getNombre(),
                                        propiedadesDto // string -> objeto deserializado
                                );
                            })
                            .toList());
            // b) Construye el objeto de respuesta para el módulo principal
            try {
                String jsonString = modulo.getPropiedades();
                if (jsonString != null && !jsonString.isEmpty()) {
                    propiedadesModDto = objectMapper.readValue(jsonString, PropiedadesModuloDto.class);
                }
            } catch (JsonProcessingException e) {
                log.error("Error al deserializar propiedades del módulo con ID {}", modulo.getId(), e);
            }
            // Se evita pasar la entidad 'modulo' completa para prevenir referencias
            // circulares.
            // Se mapean solo los campos necesarios al DTO.
            PermisoModuloTypeDto permisoDto = new PermisoModuloTypeDto();
            permisoDto.setId(modulo.getId());
            permisoDto.setEstado(modulo.getEstado().toString());
            permisoDto.setLabel(modulo.getLabel());
            permisoDto.setUrl(modulo.getUrl());
            permisoDto.setNombre(modulo.getNombre());
            permisoDto.setPropiedades(propiedadesModDto);
            permisoDto.setSubModulo(subModulosFiltrados);
            return permisoDto;
        })
                // c) Elimina los módulos que no tienen submódulos después del filtro
                .filter(permisoModulo -> !permisoModulo.getSubModulo().isEmpty())
                .toList();
    }

}
