package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.SincronizarEstudiantesDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.SincronizarEstudiantesTramitesDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.SincronizarTramitesDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.SincronizarTramitesEstudiantesDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.NotificacionesService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.SincronizarEstudiantesTramitesService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.UsuarioPersonalService;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.UsuarioPersonaModel;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.SincronizarEstudiantesTramitesRepository;
import com.minedu.planificacion.diploma.diploma_backend.shared.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SincronizarEstudiantesTramitesServiceImpl implements SincronizarEstudiantesTramitesService {

    private final SincronizarEstudiantesTramitesRepository sincronizarEstudiantesTramitesRepository;
    private final NotificacionesService notificacionesService;
    private final UsuarioPersonalService usuarioPersonalService;

    @Override
    public void sincronizarEstudiantesTramites() {
        SincronizarEstudiantesDto totalEstudiantes = sincronizarEstudiantesTramitesRepository.totalEstudiantes();
        SincronizarTramitesDto totalTramites = sincronizarEstudiantesTramitesRepository.totalTramites();
        
        if (totalEstudiantes.getTotalEstudiantes() > totalTramites.getTotalTramites()) {
            List<SincronizarEstudiantesTramitesDto> registrosEstudiantesTramites = sincronizarEstudiantesTramitesRepository.registrosEstudiantesTramites();
            for (SincronizarEstudiantesTramitesDto registro : registrosEstudiantesTramites) {
                sincronizarEstudiantesTramitesRepository.insertTramites(
                        registro.getEstudiantes(),
                        "PC",
                        LocalDate.parse(Utils.fecha()),
                        LocalDate.parse(String.format("%s-12-31", Utils.getAnio())),
                        1,
                        "SIE - Nuevo Registro");
            }
        } else if (totalEstudiantes.getTotalEstudiantes() < totalTramites.getTotalTramites()) {
            List<SincronizarTramitesEstudiantesDto> registrosTramitesEstudiantes = sincronizarEstudiantesTramitesRepository.registrosTramitesEstudiantes();
            List<String> listaRudeTramites = registrosTramitesEstudiantes.stream().map(SincronizarTramitesEstudiantesDto::getTramites).toList();

            List<UsuarioPersonaModel> listaUsuarios = usuarioPersonalService.buscarRol("ADMINISTRADOR");
            for (UsuarioPersonaModel usuario : listaUsuarios) {
                notificacionesService.crearNotificacion(
                    usuario.getIdUsuario(),
                    "Notificación", 
                    "Se encotraron mas tramites que estudiantes, los RUDE de tramites son :"+String.join(", ", listaRudeTramites) + ". Comunicarse con Soporte Técnico.",
                    "NOTIFICACION"
                );
            }
        }
    }
}
