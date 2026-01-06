package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.InformacionDistritoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.InformacionUnidadEducativaPorRueDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.PaginadoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaAvanceDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaPorRueDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaResumenDepartamentoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.UnidadEducativaResumenPorDistritoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.StorageService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.UbicacionesService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.InformacionDistritoModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.ResponseModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.UnidadEducativaPorRueModel;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.DepartamentosEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.ViewDistritos;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.UbicacionesRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.UnidadesEducativasRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.UnidadesEducativasResumenRepository;
import com.minedu.planificacion.diploma.diploma_backend.shared.PaginationUtils;
import com.minedu.planificacion.diploma.diploma_backend.shared.security.AuthenticationFacade;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UbicacionesServiceImpl implements UbicacionesService {

    private final StorageService storageService;
    private final AuthenticationFacade authenticationFacade;

    private final UbicacionesRepository ubicacionesRepository;
    private final UnidadesEducativasResumenRepository unidadesEducativasResumenRepository;
    private final UnidadesEducativasRepository unidadesEducativasRepository;

    private static final String MENSAJE_EXITO_DEPARTAMENTOS = "Departamentos obtenidos exitosamente";
    private static final String MENSAJE_EXITO_DISTRITOS = "Distritos obtenidos exitosamente";
    private static final String MENSAJE_EXITO_UNIDADES = "Unidades educativas obtenidas exitosamente";
    private static final String MENSAJE_EXITO_DISTRITOS_UNIDADES = "Unidades educativas por distrito obtenidas exitosamente";

    private static final int DEFAULT_EXPIRATION_HOURS = 1;

    @Value("${app.s3.bucket-name}")
    private String NAME_BUCKET;

    @Override
    public ResponseModel<List<DepartamentosEntity>> obtenerDepartamentos() {
        List<DepartamentosEntity> departamentos = ubicacionesRepository.listarDepartamentos();
        return ResponseModel.exito(MENSAJE_EXITO_DEPARTAMENTOS, departamentos);
    }

    @Override
    public ResponseModel<List<ViewDistritos>> obtenerTodosLosDistritos() {
        List<ViewDistritos> distritos = ubicacionesRepository.listarTodosLosDistritos();
        return ResponseModel.exito(MENSAJE_EXITO_DISTRITOS, distritos);
    }

    @Override
    public ResponseModel<List<ViewDistritos>> obtenerDistritosPorDepartamento(int idDepartamento) {
        List<ViewDistritos> distritos = ubicacionesRepository.listarDistritosPorDepartamento(idDepartamento);
        return ResponseModel.exito(MENSAJE_EXITO_DISTRITOS, distritos);
    }

    @Override
    public ResponseModel<List<UnidadEducativaAvanceDto>> listarAvancePorDistrito(int idDistrito) {
        List<UnidadEducativaAvanceDto> avance = unidadesEducativasRepository.listarAvancePorDistrito(idDistrito);
        return ResponseModel.exito(MENSAJE_EXITO_UNIDADES, avance);
    }

    @Override
    public ResponseModel<PaginadoDto<UnidadEducativaResumenDepartamentoDto>> listarUesPorDepartamentoResumenPaginado(
            int idDepartamento, int pagina, int limite, String buscar) {
        int inicio = PaginationUtils.calcularInicio(pagina, limite);

        List<UnidadEducativaResumenDepartamentoDto> resumen = unidadesEducativasResumenRepository
                .listaDepartamentoResumenPaginado(idDepartamento, limite, inicio, buscar);

        long totalRegistros = 0L;
        String rangoIndex = "";

        if (!resumen.isEmpty() && resumen.get(0).getTotalRegistros() != null) {
            totalRegistros = resumen.get(0).getTotalRegistros().longValue();
        }

        if (!resumen.isEmpty()) {
            rangoIndex = PaginationUtils.construirRangoIndex(limite, totalRegistros);
        }

        PaginadoDto<UnidadEducativaResumenDepartamentoDto> data = PaginadoDto
                .<UnidadEducativaResumenDepartamentoDto>builder()
                .datos(resumen.stream().map(obj -> {
                    if (obj.getFirmaDigitalPath() != null) {
                        obj.setFirmaDigitalPath(storageService.generateSignedUrl(NAME_BUCKET, obj.getFirmaDigitalPath().replace("%20", " "), DEFAULT_EXPIRATION_HOURS));
                    }
                    obj.setRevisionTecnicaConcat(String.format(
                        "%s/%s (%.1f%%)",
                        obj.getRevisionTecnica(),
                        obj.getTotalEstudiantes(),
                        ((obj.getRevisionTecnica().doubleValue()/obj.getTotalEstudiantes().doubleValue()) * 100)
                    ));
                    obj.setNotasFinalesConcat(String.format(
                        "%s/%s (%.1f%%)",
                        obj.getNotasFinales(),
                        obj.getTotalEstudiantes(),
                        ((obj.getNotasFinales().doubleValue()/obj.getTotalEstudiantes().doubleValue()) * 100)
                    ));
                    obj.setEstadoFirmarActa(obj.getRevisionTecnica().equals(obj.getTotalEstudiantes()));
                    return obj;
                }).collect(Collectors.toList()))
                .rangoIndex(rangoIndex)
                .totalRegistros(totalRegistros)
                .limite(limite)
                .build();

        return ResponseModel.exito(MENSAJE_EXITO_UNIDADES, data);
    }

    @Override
    public ResponseModel<PaginadoDto<UnidadEducativaResumenPorDistritoDto>> listarUesPorDistritoResumenPaginado(
            int idDistrito, int pagina, int limite, String buscar) {

        int inicio = PaginationUtils.calcularInicio(pagina, limite);

        List<UnidadEducativaResumenPorDistritoDto> resumen = unidadesEducativasResumenRepository
                .listaPorDistritoResumenPaginado(idDistrito, limite, inicio, buscar);
        String rol = authenticationFacade.getCurrentRole().orElse("SIN_ROL");

        List<UnidadEducativaResumenPorDistritoDto> filtrado = resumen.stream()
                .map(dto -> {
                    var builder = UnidadEducativaResumenPorDistritoDto.builder()
                            .codigoSieUe(dto.getCodigoSieUe())
                            .unidadEducativa(dto.getUnidadEducativa())
                            .totalRezagados(dto.getTotalRezagados())
                            .totalObservados(dto.getTotalObservados())
                            .totalPendientes(dto.getTotalPendientes())
                            .totalEstudiantes(dto.getTotalEstudiantes())
                            .totalRegistros(dto.getTotalRegistros());

                    switch (rol) {
                        case "TECSDE" -> {
                            builder.totalGenerados(dto.getTotalGenerados())
                                    .totalFirmados(dto.getTotalFirmados());
                        }
                        default -> {
                        }
                    }

                    return builder.build();
                })
                .toList();

        long totalRegistros = 0L;
        String rangoIndex = "";

        if (!filtrado.isEmpty() && filtrado.get(0).getTotalRegistros() != null) {
            totalRegistros = filtrado.get(0).getTotalRegistros().longValue();
        }

        if (!filtrado.isEmpty()) {
            rangoIndex = PaginationUtils.construirRangoIndex(limite, totalRegistros);
        }

        PaginadoDto<UnidadEducativaResumenPorDistritoDto> data = PaginadoDto
                .<UnidadEducativaResumenPorDistritoDto>builder()
                .datos(filtrado)
                .rangoIndex(rangoIndex)
                .totalRegistros(totalRegistros)
                .limite(limite)
                .build();

        return ResponseModel.exito(MENSAJE_EXITO_DISTRITOS_UNIDADES, data);
    }

    @Override
    public ResponseModel<UnidadEducativaPorRueModel> buscarUnidadEducativa(Integer rue) {
        try {
            UnidadEducativaPorRueDto rep = ubicacionesRepository.buscarInformacionUnidadEducativa(rue);
            InformacionUnidadEducativaPorRueDto informacionDirectorUnidadEducativa = ubicacionesRepository
                    .buscarInformacionUnidadEducativaDirector(rue);

            String director = String.format(
                    "%s %s %s",
                    informacionDirectorUnidadEducativa.getNombres(),
                    informacionDirectorUnidadEducativa.getPrimerApellido(),
                    informacionDirectorUnidadEducativa.getSegundoApellido()).trim();

            UnidadEducativaPorRueModel ue = new UnidadEducativaPorRueModel();
            ue.setDireccion("");
            ue.setNombre(rep.getNombre());
            ue.setRue(rep.getRue());
            ue.setDirector(director);
            ue.setNombreDepartamento(rep.getNombreDepartamento());
            return ResponseModel.exito("Informacion Unidad Educativa", ue);
        } catch (Exception e) {
            return ResponseModel.error("Informacion Unidad Educativa", HttpStatus.NOT_FOUND.value());
        }
    }

    @Override
    public ResponseModel<InformacionDistritoModel> buscarDistrito(Integer idDistrito) {
        try {
            InformacionDistritoDto distrito = ubicacionesRepository.buscarInformacionDistrito(idDistrito);

            InformacionDistritoModel info = new InformacionDistritoModel();
            info.setNombreDistrito(distrito.getNombreDistrito());
            info.setNombreDepartamento(distrito.getNombreDepartamento());
            info.setSigla(distrito.getSigla());
            return ResponseModel.exito("Informacion Distrito", info);
        } catch (Exception e) {
            return ResponseModel.error("Informacion Unidad Educativa", HttpStatus.NOT_FOUND.value());
        }
    }
}
