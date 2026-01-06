package com.minedu.planificacion.diploma.diploma_backend.application.services;

import org.springframework.web.multipart.MultipartFile;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.CargaDocumentoFirmadoDTO;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.CargaDocumentoFirmadoRezagadoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.CargaDocumentoRevisionDTO;
import com.minedu.planificacion.diploma.diploma_backend.domain.enums.TipoCargaArchivosEnum;
import com.minedu.planificacion.diploma.diploma_backend.domain.enums.TipoImagenEnum;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.UrlModel;
import com.minedu.planificacion.diploma.diploma_backend.presentation.responses.EstudiantesImagenDigitalResponse;

/**
 * Interfaz para el servicio de carga de imágenes de estudiantes
 */
public interface CargaImagenService {
    EstudiantesImagenDigitalResponse cargarImagenes(
            String codigoRude,
            TipoImagenEnum tipo,
            MultipartFile archivo);

    String verImagen(String filePath);

    UrlModel cargarArchivo(String usuario, String rol, TipoCargaArchivosEnum tipo, CargaDocumentoRevisionDTO datos, MultipartFile archivo);

    UrlModel cargarArchivoActa(String usuario, String rol, TipoCargaArchivosEnum tipo, CargaDocumentoFirmadoDTO datos, MultipartFile archivo);
}
