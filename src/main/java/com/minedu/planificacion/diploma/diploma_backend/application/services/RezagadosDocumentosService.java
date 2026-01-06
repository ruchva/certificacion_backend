package com.minedu.planificacion.diploma.diploma_backend.application.services;

import org.springframework.web.multipart.MultipartFile;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.CargaDocumentoFirmadoRezagadoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.RezagadosActaAutorizacionDistritoDto;
import com.minedu.planificacion.diploma.diploma_backend.domain.enums.TipoCargaArchivosEnum;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.UrlModel;

public interface RezagadosDocumentosService {
    public UrlModel generarDocumentoActaAutorizacionDirector(String codigoRude);

    UrlModel cargarDeclaracionJuradaRevisionTramites(String usuario, String rol, TipoCargaArchivosEnum tipo, CargaDocumentoFirmadoRezagadoDto datos, MultipartFile archivo);

    public UrlModel generarDocumentoActaAutorizacion(String codigoRude);

    UrlModel cargarArchivoActaRezagado(String usuario, String rol, TipoCargaArchivosEnum tipo, CargaDocumentoFirmadoRezagadoDto datos, MultipartFile archivo);

    RezagadosActaAutorizacionDistritoDto obtenerDatosActaAutorizacionRezagado(String codigoRude);
}


