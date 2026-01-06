package com.minedu.planificacion.diploma.diploma_backend.application.services;

import java.util.List;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.ObservacionDto;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.BandejaEstadoModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.DerivadoEstadoEstudianteModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.DerivadoEstadoModel;
import com.minedu.planificacion.diploma.diploma_backend.presentation.requests.ObservacionMensajeRequest;

public interface BandejaService {
    public BandejaEstadoModel bandejasEstados(
        int codigoRue,
        String bandejaEstado,
        String paralelo,
        int limite,
        int pagina,
        String busqueda,
        String busquedaTipo,
        String orden,
        Integer gestion,
        Boolean esRezagado
    );

    public BandejaEstadoModel bandejasEstados(
        int codigoRue,
        String bandejaEstado,
        String paralelo,
        int limite,
        int pagina,
        String busqueda,
        String busquedaTipo,
        String orden,
        Integer gestion
    );

    public String marcarComoObservado(String codigoRude, Integer idObservacion, ObservacionMensajeRequest observacionMensaje, String userName);

    public java.util.List<ObservacionDto> listarObservacionesPorTipo(String tipo);

    public DerivadoEstadoModel derivarBandeja(int rue, String paralelo, String derivarNombre);

    public DerivadoEstadoEstudianteModel derivarBandejaEstudiante(String rude, String userName);

    public DerivadoEstadoEstudianteModel derivarBandejaEstudianteDirector(String rude, String userName, String rol);

    public void updateBandejaEstado(String estado, String estadoAnterior, List<String> codigoRude);
}
