package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import org.springframework.stereotype.Service;

import com.google.gson.Gson;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.EstadisticasCacheDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObtenerEstadisticasAdministradorDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObtenerEstadisticasDirectorUnidadEducativaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObtenerEstadisticasTecnicoDistritalDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObtenerEstadisticasTecnicoLegalizacionDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.EstadisticasService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.UsuarioPersonalService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.EstadisticasAdministradorModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.EstadisticasDirectorUnidadEducativaModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.EstadisticasTecnicoDistritalModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.EstadisticasTecnicoLegalizacionModel;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.EstadisticasCacheRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.EstadisticasDatosRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class EstadisticasServiceImpl implements EstadisticasService {
    private final UsuarioPersonalService usuarioPersonalService;
    private final EstadisticasDatosRepository estadisticasDatosRepository;
    private final EstadisticasCacheRepository estadisticasCacheRepository;

    private final String DIRECTOR_UNIDAD_EDUCATIVA = "DIRECTOR_UNIDAD_EDUCATIVA";
    private final String TECNICO_DISTRITAL = "TECNICO_DISTRITAL";
    private final String TECNICO_LEGALIZACION = "TECNICO_LEGALIZACION";
    private final String ADMINISTRADOR = "ADMINISTRADOR";

    @Override
    public EstadisticasDirectorUnidadEducativaModel obtenerEstadisticasDirectorUnidadEducativa(Long codigoRue) {
        ObtenerEstadisticasDirectorUnidadEducativaDto dto;
        Gson gson = new Gson();

        EstadisticasCacheDto estadisticasCache = estadisticasCacheRepository.obtenerEstadisticas(DIRECTOR_UNIDAD_EDUCATIVA, codigoRue);

        if (estadisticasCache != null) {
            dto = gson.fromJson(estadisticasCache.getDatos(), ObtenerEstadisticasDirectorUnidadEducativaDto.class);
        } else {
            dto = estadisticasDatosRepository.obtenerEstadisticasDirectorUnidadEducativa(codigoRue);
            estadisticasCacheRepository.insertarEstadisticas(DIRECTOR_UNIDAD_EDUCATIVA, codigoRue, gson.toJson(dto));
        }

        EstadisticasDirectorUnidadEducativaModel estadisticas = new EstadisticasDirectorUnidadEducativaModel();
        estadisticas.setTotalEstudiantes(dto.getTotalEstudiantesInscritos());
        estadisticas.setTotalRequisitosCompletos(dto.getTotalEstudiantesCompletos());
        estadisticas.setTotalRequisitosPendientes(dto.getTotalEstudiantesPendientes());
        estadisticas.setTotalObservados(dto.getTotalEstudiantesObservados());
        estadisticas.setTotalCorrecciones(dto.getTotalCorrecciones());
        estadisticas.setTotalDerivados(dto.getTotalDerivados());
        estadisticas.setTotalRevision(dto.getTotalRevision());
        estadisticas.setTotalGeneracion(dto.getTotalGeneracion());

        return estadisticas;
    }

    @Override
    public EstadisticasTecnicoDistritalModel obtenerEstadisticasTecnicoDistrital(String usuario, String rol) {
        Long codigoDistrital = usuarioPersonalService.buscar(usuario, rol).getIdDistrito();

        ObtenerEstadisticasTecnicoDistritalDto dto;
        Gson gson = new Gson();

        EstadisticasCacheDto estadisticasCache = estadisticasCacheRepository.obtenerEstadisticas(TECNICO_DISTRITAL, codigoDistrital);

        if (estadisticasCache != null) {
            dto = gson.fromJson(estadisticasCache.getDatos(), ObtenerEstadisticasTecnicoDistritalDto.class);
        } else {
            dto = estadisticasDatosRepository.obtenerEstadisticasTecnicoDistrital(codigoDistrital);
            estadisticasCacheRepository.insertarEstadisticas(TECNICO_DISTRITAL, codigoDistrital, gson.toJson(dto));
        }

        EstadisticasTecnicoDistritalModel estadisticas = new EstadisticasTecnicoDistritalModel();
        estadisticas.setTotalEstudiantes(dto.getTotalEstudiantesInscritos());
        estadisticas.setTotalFotografias(dto.getTotalFotografia());
        estadisticas.setTotalDeclaracionJurada(dto.getTotalDeclaracionJurada());
        estadisticas.setTotalDeclaracionJuradaDirector(dto.getTotalDeclaracionJuradaDirectores());
        estadisticas.setTotalCorrecciones(dto.getTotalCorrecciones());
        estadisticas.setTotalRevision(dto.getTotalRevision());
        estadisticas.setTotalGeneracion(dto.getTotalGeneracion());
        estadisticas.setTotalEntrega(dto.getTotalEntrega());

        return estadisticas;
    }

    @Override
    public EstadisticasTecnicoLegalizacionModel obtenerEstadisticasTecnicoLegalizacion(String usuario, String rol) {
        Long idDepartamento = usuarioPersonalService.buscar(usuario, rol).getIdDepartamento();

        ObtenerEstadisticasTecnicoLegalizacionDto dto;
        Gson gson = new Gson();

        EstadisticasCacheDto estadisticasCache = estadisticasCacheRepository.obtenerEstadisticas(TECNICO_LEGALIZACION, idDepartamento);

        if (estadisticasCache != null) {
            dto = gson.fromJson(estadisticasCache.getDatos(), ObtenerEstadisticasTecnicoLegalizacionDto.class);
        } else {
            dto = estadisticasDatosRepository.obtenerEstadisticasTecnicoLegalizacion(idDepartamento);
            estadisticasCacheRepository.insertarEstadisticas(TECNICO_LEGALIZACION, idDepartamento, gson.toJson(dto));
        }

        EstadisticasTecnicoLegalizacionModel estadisticas = new EstadisticasTecnicoLegalizacionModel();
        estadisticas.setTotalEstudiantes(dto.getTotalEstudiantesInscritos());
        estadisticas.setTotalFotografias(dto.getTotalFotografia());
        estadisticas.setTotalDeclaracionJurada(dto.getTotalDeclaracionJurada());
        estadisticas.setTotalDeclaracionJuradaDirector(dto.getTotalDeclaracionJuradaDirectores());
        estadisticas.setTotalCorrecciones(dto.getTotalCorrecciones());
        estadisticas.setTotalRevision(dto.getTotalRevision());
        estadisticas.setTotalGeneracion(dto.getTotalGeneracion());
        estadisticas.setTotalEntrega(dto.getTotalEntrega());

        return estadisticas;
    }

    @Override
    public EstadisticasAdministradorModel obtenerEstadisticasAdministrador(String usuario) {
        ObtenerEstadisticasAdministradorDto dto;
        Gson gson = new Gson();

        EstadisticasCacheDto estadisticasCache = estadisticasCacheRepository.obtenerEstadisticas(ADMINISTRADOR, 0L);

        if (estadisticasCache != null) {
            dto = gson.fromJson(estadisticasCache.getDatos(), ObtenerEstadisticasAdministradorDto.class);
        } else {
            dto = estadisticasDatosRepository.obtenerEstadisticasAdministrador();
            estadisticasCacheRepository.insertarEstadisticas(ADMINISTRADOR, 0L, gson.toJson(dto));
        }

        EstadisticasAdministradorModel estadisticas = new EstadisticasAdministradorModel();
        estadisticas.setTotalEstudiantes(dto.getTotalEstudiantesInscritos());
        estadisticas.setTotalFotografias(dto.getTotalFotografia());
        estadisticas.setTotalDeclaracionJurada(dto.getTotalDeclaracionJurada());
        estadisticas.setTotalDeclaracionJuradaDirector(dto.getTotalDeclaracionJuradaDirectores());
        estadisticas.setTotalCorrecciones(dto.getTotalCorrecciones());
        estadisticas.setTotalRevision(dto.getTotalRevision());
        estadisticas.setTotalGeneracion(dto.getTotalGeneracion());
        estadisticas.setTotalEntrega(dto.getTotalEntrega());

        return estadisticas;
    }

    @Override
    public void estadisticasUpdate() {
        Gson gson = new Gson();

        for (EstadisticasCacheDto est : estadisticasCacheRepository.obtenerTodosEstadisticas(DIRECTOR_UNIDAD_EDUCATIVA)) {
            ObtenerEstadisticasDirectorUnidadEducativaDto dto = estadisticasDatosRepository.obtenerEstadisticasDirectorUnidadEducativa(est.getIdentificador());
            estadisticasCacheRepository.actualizarEstadisticas(DIRECTOR_UNIDAD_EDUCATIVA, est.getIdentificador(), gson.toJson(dto));
        }
        for (EstadisticasCacheDto est : estadisticasCacheRepository.obtenerTodosEstadisticas(TECNICO_DISTRITAL)) {
            ObtenerEstadisticasTecnicoDistritalDto dto = estadisticasDatosRepository.obtenerEstadisticasTecnicoDistrital(est.getIdentificador());
            estadisticasCacheRepository.actualizarEstadisticas(TECNICO_DISTRITAL, est.getIdentificador(), gson.toJson(dto));
        }
        for (EstadisticasCacheDto est : estadisticasCacheRepository.obtenerTodosEstadisticas(TECNICO_LEGALIZACION)) {
            ObtenerEstadisticasTecnicoLegalizacionDto dto = estadisticasDatosRepository.obtenerEstadisticasTecnicoLegalizacion(est.getIdentificador());
            estadisticasCacheRepository.actualizarEstadisticas(TECNICO_LEGALIZACION, est.getIdentificador(), gson.toJson(dto));
        }
        for (EstadisticasCacheDto est : estadisticasCacheRepository.obtenerTodosEstadisticas(ADMINISTRADOR)) {
            ObtenerEstadisticasAdministradorDto dto = estadisticasDatosRepository.obtenerEstadisticasAdministrador();
            estadisticasCacheRepository.actualizarEstadisticas(ADMINISTRADOR, est.getIdentificador(), gson.toJson(dto));
        }
    }
}
