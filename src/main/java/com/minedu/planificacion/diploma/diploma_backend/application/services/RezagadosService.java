package com.minedu.planificacion.diploma.diploma_backend.application.services;

import java.util.Map;

import org.springframework.security.core.Authentication;

import com.minedu.planificacion.diploma.diploma_backend.domain.models.BandejaEstadoModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.RezagadosCambioEstadoModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.RezagadosDerivadoModel;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.UrlModel;

public interface RezagadosService {
	public BandejaEstadoModel bandejasEstados(
			Integer codigoRue,
			Integer codigoDepartamento,
			String bandejaEstado,
			String paralelo,
			int limite,
			int pagina,
			String busqueda,
			String busquedaTipo,
			String orden,
			Integer gestion,
			Boolean esRezagado);

	public RezagadosCambioEstadoModel cambioEstado(String codigoRude);

	public RezagadosDerivadoModel derivarEstudiante(String usuario, String rol, String codigoRude);

	public Map<String, Object> generarDiplomaPorEstudiante(Authentication usuario, String codigoRude);
	
	public UrlModel obtenerDiplomaFirmado(String codigoRude);
}
