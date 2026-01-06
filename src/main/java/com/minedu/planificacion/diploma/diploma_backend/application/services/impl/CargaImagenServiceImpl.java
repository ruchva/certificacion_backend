package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.CargaDocumentoFirmadoDTO;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.CargaDocumentoFirmadoRezagadoDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.CargaDocumentoRevisionDTO;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.InformacionUnidadEducativaDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.CargaImagenService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.StorageService;
import com.minedu.planificacion.diploma.diploma_backend.domain.enums.TipoCargaArchivosEnum;
import com.minedu.planificacion.diploma.diploma_backend.domain.enums.TipoImagenEnum;
import com.minedu.planificacion.diploma.diploma_backend.domain.events.ActaFirmadaCargadaEvent;
import com.minedu.planificacion.diploma.diploma_backend.domain.events.ActaFirmadaCargadaRezagadoEvent;
import com.minedu.planificacion.diploma.diploma_backend.domain.events.FotografiaCargadaEvent;
import com.minedu.planificacion.diploma.diploma_backend.domain.models.UrlModel;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.EstudianteDocumentoEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.UsuarioEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection.InformacionEstudianteProjection;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.DocumentoRevisionRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.EstudiantesRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.UnidadesEducativasRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.UsuarioRepository;
import com.minedu.planificacion.diploma.diploma_backend.presentation.responses.EstudiantesImagenDigitalResponse;
import com.minedu.planificacion.diploma.diploma_backend.shared.Utils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CargaImagenServiceImpl implements CargaImagenService {
    @Value("${app.s3.bucket-name}")
    private String BUCKET_NAME;
    private static final int EXPIRATION_HOURS = 1;
    private final EstudiantesRepository estudiantesRepository;
    private final DocumentoRevisionRepository documentoRevisionRepository;
    private final UsuarioRepository usuarioRepository;
    private final StorageService storageService;
    private final ApplicationEventPublisher eventPublisher;
    private final UnidadesEducativasRepository unidadesEducativasRepository;

    @Override
    @Transactional
    public EstudiantesImagenDigitalResponse cargarImagenes(String codigoRude, TipoImagenEnum tipo, MultipartFile archivo) {
        EstudiantesImagenDigitalResponse response = new EstudiantesImagenDigitalResponse();

        if (archivo == null || archivo.isEmpty()) {
            response.setMensaje("Archivo vacío o no proporcionado");
            return response;
        }

        if (tipo == null) {
            response.setMensaje("Tipo de imagen no especificado");
            return response;
        }

        try {
            InformacionEstudianteProjection informacionEstudiante = estudiantesRepository.findEstudiantePorCodigoRude(codigoRude);

            String extension = obtenerExtension(archivo.getOriginalFilename());
            String nombreArchivo = codigoRude + extension;

            String anio = Utils.getAnio();
            String nombreDepartamento = informacionEstudiante.getNombreDepartamento();
            int codigoDistrito = informacionEstudiante.getCodigoDistrito();
            int codigoRue = informacionEstudiante.getCodigoRue();
            String paralelo = informacionEstudiante.getParalelo();

            String filePath = Utils.buildArchivoPath(anio, nombreDepartamento, codigoDistrito, codigoRue, paralelo, codigoRude, tipo.getValor().toLowerCase(), extension);
            String s3Key = filePath;

            File fileTemp = new File("/tmp/" + nombreArchivo);
            archivo.transferTo(fileTemp);

            String url = storageService.uploadFile(BUCKET_NAME, fileTemp, s3Key);

            boolean esActualizacion = existeDocumento(codigoRude, tipo);

            if (esActualizacion) {
                estudiantesRepository.updateDocumento(codigoRude, tipo.getValor(), s3Key, archivo.getOriginalFilename(), archivo.getContentType(), "ACTIVO");
                log.info("Documento {} actualizado para estudiante {}", tipo.getValor(), codigoRude);
            } else {
                estudiantesRepository.insertDocumento(codigoRude, tipo.getValor(), s3Key, archivo.getOriginalFilename(), archivo.getContentType(), "ACTIVO");
                log.info("Nuevo documento {} creado para estudiante {}", tipo.getValor(), codigoRude);
            }

            configurarRespuesta(response, tipo, url, esActualizacion);
            fileTemp.delete();

            eventPublisher.publishEvent(new FotografiaCargadaEvent(this, codigoRude, tipo.getValor()));

        } catch (IOException e) {
            log.error("Error al cargar archivo para estudiante RUDE={}, tipo={}", codigoRude, tipo, e);
            response.setMensaje("Error al cargar archivo: " + e.getMessage());
        }

        return response;
    }

    @Override
    public String verImagen(final String filePath) {
        String urlFoto = "";
        try {
            return storageService.generateSignedUrl(BUCKET_NAME, filePath, EXPIRATION_HOURS);
        } catch (Exception e) {
            log.error("Error al obtener imágenes del filePath ID={}", filePath, e);
        }
        return urlFoto;
    }

    private String obtenerExtension(String nombreArchivo) {
        if (nombreArchivo != null && nombreArchivo.contains(".")) {
            return nombreArchivo.substring(nombreArchivo.lastIndexOf("."));
        }
        return ".png";
    }

    private boolean existeDocumento(String codigoRude, TipoImagenEnum tipo) {
        EstudianteDocumentoEntity documento = estudiantesRepository.findDocumentoPorTipo(codigoRude, tipo.getValor());
        return documento != null;
    }

    private void configurarRespuesta(EstudiantesImagenDigitalResponse response, TipoImagenEnum tipo, String url,
            boolean esActualizacion) {
        String mensaje = esActualizacion ? "actualizada" : "cargada";

        if (tipo == TipoImagenEnum.DECLARACION_JURADA) {
            response.setArchivoDeclaracion(url);
            response.setMensaje("Declaración jurada " + mensaje + " exitosamente");
            log.info("Declaración jurada procesada - URL: {}", url);
        } else if (tipo == TipoImagenEnum.FOTOGRAFIA) {
            response.setArchivoFoto(url);
            response.setMensaje("Fotografía " + mensaje + " exitosamente");
            log.info("Fotografía procesada - URL: {}", url);
        } else if (tipo == TipoImagenEnum.DECLARACION_JURADA_FIRMADA) {
            response.setArchivoDeclaracionFirmada(url);
            response.setMensaje("Declaracion Jurada Firmada " + mensaje + " exitosamente");
            log.info("Fotografía procesada - URL: {}", url);
        } else {
            response.setMensaje("Tipo de documento no reconocido: " + tipo.getValor());
            log.warn("Tipo de documento no reconocido: {}", tipo.getValor());
        }
    }

    public UrlModel cargarArchivo(String usuario, String rol, TipoCargaArchivosEnum tipo, CargaDocumentoRevisionDTO datos, MultipartFile archivo) {
        try {
            System.out.println(datos.getCodigoRue());
            InformacionUnidadEducativaDto informacionUnidadEducativa = unidadesEducativasRepository.obtenerUnidadEducativaPorCodigoRue(datos.getCodigoRue());
            UrlModel response = new UrlModel();

            String anio = Utils.getAnio();
            String nombreArchivoOriginal = archivo.getOriginalFilename();

            String s3Key = String.format("%s/%s/%s/%s/%s/%s",
                    anio,
                    informacionUnidadEducativa.getDepartamento(),
                    informacionUnidadEducativa.getIdDistrito(),
                    informacionUnidadEducativa.getCodigoRue(),
                    datos.getParalelo(),
                    tipo.getValor() + "_" + nombreArchivoOriginal);

            log.info("Cargando archivo en path: {}", s3Key);

            File fileTemp = new File("/tmp/" + tipo.getValor() + "_" + nombreArchivoOriginal);
            archivo.transferTo(fileTemp);

            String url = storageService.uploadFile(BUCKET_NAME, fileTemp, s3Key);

            response.setUrl(url);

            fileTemp.delete();

            Integer idUsuario = null;
            try {
                UsuarioEntity usuarioEntity = usuarioRepository.findByUsuario(usuario).orElse(null);
                if (usuarioEntity != null) {
                    idUsuario = usuarioEntity.getId().intValue();
                }
            } catch (Exception e) {
                log.warn("No se pudo obtener el ID del usuario {}", usuario);
            }

            boolean esActualizacion = documentoRevisionRepository.findDocumentoUsuario(idUsuario, tipo.getValor(), s3Key) != null;

            documentoRevisionRepository.desactivarDocumentosAnteriores(tipo.getValor(), s3Key, idUsuario);

            if (esActualizacion) {
                documentoRevisionRepository.updateDocumentoRevision(
                        s3Key,
                        tipo.getValor(),
                        s3Key,
                        archivo.getOriginalFilename(),
                        archivo.getContentType(),
                        "ACTIVO",
                        idUsuario,
                        rol);
                log.info("Documento {} actualizado para revisión {} por usuario {} con rol {}", tipo.getValor(), s3Key, usuario, rol);
            } else {
                documentoRevisionRepository.insertDocumentoRevision(
                        tipo.getValor(),
                        archivo.getOriginalFilename(),
                        s3Key,
                        archivo.getContentType(),
                        idUsuario,
                        rol,
                        "ACTIVO");
                log.info("Nuevo documento {} creado para revisión {} por usuario {} con rol {}", tipo.getValor(), s3Key, usuario, rol);
            }

            log.info("Archivo {} cargado exitosamente por usuario {} con rol {} en path {}", tipo.getValor(), usuario, rol, s3Key);

            return response;
        } catch (IOException e) {
            log.error("Error al cargar archivo: {}", e.getMessage(), e);
            throw new RuntimeException("Error al cargar el archivo: " + e.getMessage());
        }
    }

    @Override
    public UrlModel cargarArchivoActa(String usuario, String rol, TipoCargaArchivosEnum tipo,
            CargaDocumentoFirmadoDTO datos, MultipartFile archivo) {

        log.info("Iniciando carga de archivo de acta firmada para distrito {} y gestión {} por usuario {} con rol {}",
                datos.getCodigoDistrito(), datos.getGestion(), usuario, rol);

        if (!TipoCargaArchivosEnum.ACTA_FIRMADA.equals(tipo)) {
            throw new IllegalArgumentException("Permiso no aceptado: no puede subir este tipo de archivo");
        }

        UrlModel urlModel = new UrlModel();

        String fileName = String.format("firmado_acta_autorizacion_emision_distrito_%s.pdf", datos.getCodigoDistrito());
        String filePathDest = String.format("%s/%s/%s/%s",
                datos.getGestion(),
                datos.getNombreDepartamento(),
                datos.getCodigoDistrito(),
                fileName);

        Path destino = Paths.get(System.getProperty("java.io.tmpdir"), fileName);

        try {
            Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

            storageService.uploadFile(BUCKET_NAME, destino.toFile(), filePathDest);

            documentoRevisionRepository.desactivarDocumentosAnteriores(
                    "FIRMADO_ACTA_AUTORIZACION_EMISION_DIPLOMAS_DISTRITO", filePathDest, 0);

            documentoRevisionRepository.insertDocumentoRevision(
                    "FIRMADO_ACTA_AUTORIZACION_EMISION_DIPLOMAS_DISTRITO",
                    fileName,
                    filePathDest,
                    "application/pdf",
                    0,
                    "RESLEG",
                    "ACTIVO");

            String signedUrl = this.verImagen(filePathDest);
            urlModel.setUrl(signedUrl);
            log.info("Iniciando evento para generar los diplomas para distrito {} y gestión {}",
                    datos.getCodigoDistrito(), datos.getGestion());

                    // TODO -- 
            eventPublisher.publishEvent(
                new ActaFirmadaCargadaEvent(
                   datos.getCodigoDistrito(),
                    datos.getGestion()
                )
            );

            return urlModel;

        } catch (IOException e) {
            log.error("Error al guardar temporalmente el archivo {}", filePathDest, e);
            throw new RuntimeException("Error al guardar el archivo temporalmente: " + e.getMessage(), e);

        } catch (Exception e) {
            log.error("Error al cargar archivo a S3 o registrar en BD {}", filePathDest, e);
            throw new RuntimeException("Error durante la carga del archivo: " + e.getMessage(), e);

        } finally {
            try {
                Files.deleteIfExists(destino);
            } catch (IOException ex) {
                log.warn("No se pudo eliminar el archivo temporal {}", destino, ex);
            }
        }
    }

}
