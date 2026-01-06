package com.minedu.planificacion.diploma.diploma_backend.application.services.impl;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.DiplomaCertificacionDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.DiplomaForSignatureDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.DiplomaGenerateDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.DiplomaJobDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.DiplomaResultDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.DiplomaSignedDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.DistritoDiplomasResumenDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.FirmaRequestDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.FirmaResultDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.JobProgressDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.WorkerRequestDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.WorkerResultDto;
import com.minedu.planificacion.diploma.diploma_backend.application.services.BandejaService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.DiplomaService;
import com.minedu.planificacion.diploma.diploma_backend.application.services.StorageService;
import com.minedu.planificacion.diploma.diploma_backend.domain.interfaces.HttpService;
import com.minedu.planificacion.diploma.diploma_backend.domain.ports.EmailSenderPort;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.config.AppConfig;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.DepartamentosEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.DiplomaEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.LoteImpresionEntity;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.projection.DiplomaGenerateProjection;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.DiplomaRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.DiplomasResumenRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.LoteImpresionRepository;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.repositories.TramitesRepository;
import com.minedu.planificacion.diploma.diploma_backend.shared.ZipUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

@Slf4j
@Service
@RequiredArgsConstructor
public class DiplomaServiceImpl implements DiplomaService {

    private final SimpMessagingTemplate messagingTemplate;
    private final Executor taskExecutor;
    private final AppConfig appConfig;
    private final DiplomaRepository diplomaRepository;
    private final LoteImpresionRepository loteImpresionRepository;
    private final TramitesRepository tramitesRepository;
    private final DiplomasResumenRepository diplomasResumenRepository;
    private final WebClient webClient;
    private final StorageService storageService;
    private final HttpService httpService;
    private final EmailSenderPort emailSender;
    private final BandejaService bandejaService;
    private final RedisJobQueueImpl redisJobQueueService;

    @Value("${api.servicio.diploma.generate.sync}")
    private String urlGenerateSync;

    @Value("${api.servicio.diploma.generate.async}")
    private String urlGenerateAsync;

    @Value("${app.jacobitus.api.firma.lote}")
    private String wrapperFirmaLoteUrl;

    @Value("${app.s3.bucket-name}")
    private String bucketName;

    @Override
    @Transactional(readOnly = true)
    public DistritoDiplomasResumenDto obtenerResumenDiplomasPorDistrito(Long idDistrito) {
        return diplomasResumenRepository.findResumenPorDistrito(idDistrito).orElse(null);
    }

    @Override
    @Transactional
    public List<DiplomaGenerateDto> getDatosDiplomaByCodigoRude(String codigoRude) {
        List<DiplomaGenerateProjection> proyecciones = tramitesRepository.findByCodigoRude(codigoRude);
        return proyecciones.stream().map(this::convertirA_Dto).toList();
    }

    @Override
    public List<DiplomaGenerateDto> getDatosDiplomaByCodigoSieUE(Long codigoSieUE) {
        List<DiplomaGenerateProjection> proyecciones = tramitesRepository.findByCodigoSieUE(codigoSieUE);
        return proyecciones.stream().map(this::convertirA_Dto).toList();
    }

    @Override
    public List<DiplomaGenerateDto> getDatosDiplomaByCodigoSieUEParalelo(Long codigoSieUE, String paralelo) {
        List<DiplomaGenerateProjection> proyecciones = tramitesRepository.findByCodigoSieUEParalelo(codigoSieUE,
                paralelo);
        return proyecciones.stream().map(this::convertirA_Dto).toList();
    }

    @Override
    public List<DiplomaGenerateDto> getDatosDiplomaByDistrito(Long distrito) {
        List<DiplomaGenerateProjection> proyecciones = tramitesRepository.findByDistrito(distrito);
        return proyecciones.stream().map(this::convertirA_Dto).toList();
    }

    @Override
    public List<DiplomaGenerateDto> getDatosDiplomaByDistritoCodigoSieUE(Long distrito, Long codigoSieUE) {
        List<DiplomaGenerateProjection> proyecciones = tramitesRepository.findByDistritoCodigoSieUE(distrito,
                codigoSieUE);
        return proyecciones.stream().map(this::convertirA_Dto).toList();
    }

    @Override
    public DepartamentosEntity getDepartamentoByDistrito(Long idDistrito) {
        return tramitesRepository.getDepartamentoByDistrito(idDistrito).orElse(null);
    }

    public void sendGenerationRequestToExternalWorker(WorkerRequestDto data) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            String jsonPayload = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(data);
            log.info("Enviando la siguiente petición al worker ({}):\n{}", urlGenerateSync, jsonPayload);
        } catch (JsonProcessingException e) {
            log.error("Error al serializar el payload del WorkerRequestDto a JSON", e);
        }

        List<DiplomaResultDto> workerResponse = webClient.post()
                .uri(urlGenerateAsync)
                .bodyValue(data)
                .retrieve()
                .bodyToFlux(DiplomaResultDto.class).collectList()
                .doOnError(error -> {
                    log.error("Error en la comunicación con el worker: URL={}, Causa={}", urlGenerateAsync,
                            error.getMessage());
                })
                .block();

        if (workerResponse != null) {
            try {
                log.info("Respuesta recibida del worker ({} diplomas generados):\n{}", workerResponse.size(),
                        new ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(workerResponse));
            } catch (JsonProcessingException e) {
                log.error("Error al serializar la respuesta del worker a JSON", e);
            }
        }
    }

    public void requestDiplomaForSignatureSync(FirmaRequestDto data) {
        try {
            // Usamos ObjectMapper para un string JSON "bonito"
            ObjectMapper mapper = new ObjectMapper();
            String jsonPayload = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(data);
            log.info("Enviando petición a Jacubito Wrapper ({}):\n{}", wrapperFirmaLoteUrl, jsonPayload);
        } catch (JsonProcessingException e) {
            log.error("Error al serializar payload del FirmaRequestDto a JSON", e);
        }

        List<FirmaResultDto> wrapperResponse = webClient.post().uri(wrapperFirmaLoteUrl).bodyValue(data).retrieve()
                .bodyToFlux(FirmaResultDto.class).collectList().block();

        if (wrapperResponse != null) {
            try {
                log.info("Respuesta de Jacubito Wrapper ({} diplomas firmados):\n{}", wrapperResponse.size(),
                        new ObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(wrapperResponse));
            } catch (JsonProcessingException e) {
                log.error("Error al serializar la respuesta del servicio de firma a JSON", e);
            }
        }
    }

    private DiplomaGenerateDto convertirA_Dto(DiplomaGenerateProjection proyeccion) {
        DiplomaGenerateDto dto = new DiplomaGenerateDto();
        dto.setSerie(proyeccion.getSerie());
        dto.setDepartamento(proyeccion.getDepartamento());
        dto.setDistrito(proyeccion.getDistrito());
        dto.setCodigoRue(proyeccion.getCodigoRue());
        dto.setParalelo(proyeccion.getParalelo());
        dto.setCodigoRude(proyeccion.getCodigoRude());
        dto.setEspecialidad(proyeccion.getEspecialidad());
        dto.setNombreCompleto(proyeccion.getNombreCompleto());
        dto.setLugarNacimiento(proyeccion.getLugarNacimiento());
        dto.setFechaNacimiento(proyeccion.getFechaNacimiento());
        dto.setCiudadEmision(proyeccion.getCiudadEmision());
        dto.setDiaEmision(proyeccion.getDiaEmision());
        dto.setMesAnioEmision(proyeccion.getMesAnioEmision());
        dto.setCodigoBarras2(proyeccion.getCodigoBarras2());
        dto.setFirma1(proyeccion.getFirma1());
        dto.setCargo1(proyeccion.getCargo1());
        dto.setIdTramite(proyeccion.getIdTramite());
        dto.setFotoPath(proyeccion.getFotoPath());
        return dto;
    }

    @Override
    public void requestGenerateDiplomaSync(WorkerRequestDto data) {
        // Este método permanece síncrono para casos de uso específicos (ej. por el
        // endpoint de RUDE)
        sendGenerationRequestToExternalWorker(data);
    }

    @Override
    public String initiateMassiveDiplomaGenerationAsync(WorkerRequestDto data, String username) {
        String jobId = "generacion-" + UUID.randomUUID().toString().substring(0, 8);

        CompletableFuture.runAsync(() -> {
            try {
                List<DiplomaGenerateDto> diplomas = data.getDiplomas();
                if (diplomas == null || diplomas.isEmpty()) {
                    log.warn("No hay diplomas para procesar en el job {}", jobId);
                    return;
                }

                Long idLote = data.getLoteRequestInfo() != null ? data.getLoteRequestInfo().getIdLote() : null;
                int totalDiplomas = diplomas.size();

                log.info("Job [{}]: Encolando {} diplomas para generación masiva (lote: {})",
                        jobId, totalDiplomas, idLote);

                int encolados = 0;
                for (DiplomaGenerateDto diploma : diplomas) {
                    try {
                        DiplomaJobDto job = DiplomaJobDto.builder()
                                .jobId(jobId + "-" + diploma.getCodigoRude())
                                .diploma(diploma)
                                .status("PENDING")
                                .idLote(idLote != null ? idLote : diploma.getIdLote())
                                .createdAt(LocalDateTime.now())
                                .totalDocuments(1)
                                .processedDocuments(0)
                                .username(username)
                                .build();

                        redisJobQueueService.setQueueKeyPrefix("diploma-generacion");
                        redisJobQueueService.enqueueJob("generacion", job);
                        encolados++;

                        if (encolados % 100 == 0) {
                            log.info("Job [{}]: Encolados {}/{} diplomas", jobId, encolados, totalDiplomas);
                        }
                    } catch (Exception e) {
                        log.error("Error encolando diploma RUDE {}: {}",
                                diploma.getCodigoRude(), e.getMessage());
                    }
                }

                log.info("Job [{}]: Encolamiento completado. {}/{} diplomas encolados exitosamente",
                        jobId, encolados, totalDiplomas);

            } catch (Exception e) {
                log.error("Error en el proceso asíncrono de generación para job {}: {}", jobId, e.getMessage(), e);
            }
        }, taskExecutor);
        return jobId;
    }

    @Override
    @Transactional
    public void saveWorkerResult(WorkerResultDto workerResult) {
        String jobId = workerResult.getJobId();
        try {
            List<DiplomaResultDto> diplomas = workerResult.getDiplomas();
            if (diplomas == null || diplomas.isEmpty()) {
                log.warn("Job [{}]: No se recibieron diplomas para procesar", jobId);
                return;
            }

            List<DiplomaEntity> diplomasAGuardar = new ArrayList<>(diplomas.size());
            List<String> codigosRude = new ArrayList<>(diplomas.size());

            for (DiplomaResultDto diplomaDto : diplomas) {
                Long idLote = diplomaDto.getIdLote();
                if (idLote == null) {
                    log.warn("Job [{}]: Diploma sin idLote asignado, se omitirá. RUDE: {}", jobId,
                            diplomaDto.getCodigoRude());
                    continue;
                }

                Optional<LoteImpresionEntity> loteOpt = loteImpresionRepository.findById(idLote);
                if (loteOpt.isEmpty()) {
                    log.warn("Job [{}]: Lote no encontrado: {}. Omitiendo diploma RUDE: {}", jobId, idLote,
                            diplomaDto.getCodigoRude());
                    continue;
                }
                LoteImpresionEntity lote = loteOpt.get();

                DiplomaEntity diplomaEntity = mapDtoToEntity(diplomaDto, lote);
                diplomaEntity.setCodVerificacionAmigable(generaCodVerificacionAmigable(11));
                diplomasAGuardar.add(diplomaEntity);
                codigosRude.add(diplomaDto.getCodigoRude());

                // Incremento atómico por cada diploma
                loteImpresionRepository.incrementGenerado(idLote, 1);
                log.info("Job [{}]: Lote {} - generados incrementados en 1 (RUDE: {})", jobId, idLote,
                        diplomaDto.getCodigoRude());
            }

            if (!diplomasAGuardar.isEmpty()) {
                diplomaRepository.saveAll(diplomasAGuardar);
                log.info("Job [{}]: Guardados {} diplomas", jobId, diplomasAGuardar.size());

                bandejaService.updateBandejaEstado("DG", "PC", codigosRude);
            }

        } catch (Exception e) {
            log.error("Error en saveWorkerResult para job {}: {}", jobId, e.getMessage(), e);
            throw new RuntimeException("Error guardando resultados del worker", e);
        }
    }

    @Override
    @Transactional
    public Long createLoteImpresion(WorkerResultDto.LoteInfo loteInfo) {
        Optional<LoteImpresionEntity> existente = loteImpresionRepository
                .findExisting(
                        loteInfo.getCodSieUe(),
                        loteInfo.getIdDistrito(),
                        loteInfo.getIdDepartamento(),
                        1 // 1 = generado
                );
        if (existente.isPresent()) {
            log.warn("Lote ya existente para esta UE/distrito/departamento. ID {}",
                    existente.get().getIdLote());
            return existente.get().getIdLote();
        }
        LoteImpresionEntity lote = new LoteImpresionEntity();
        lote.setDescripcion(loteInfo.getDescripcion());
        lote.setIdDistrito(loteInfo.getIdDistrito());
        lote.setFechaRegistro(LocalDate.now());
        lote.setUsuarioRegistro(loteInfo.getUsuarioRegistro());
        lote.setEstado(1); // 1 = generado
        lote.setCodSieUe(loteInfo.getCodSieUe());
        lote.setIdDepartamento(loteInfo.getIdDepartamento());
        lote.setCantidad(loteInfo.getCantidad());
        lote.setGenerado(0); // Inicializar contador en 0
        //
        LoteImpresionEntity loteGuardado = loteImpresionRepository.save(lote);
        log.info("Lote de impresión creado: ID={}, cantidad esperada={}", loteGuardado.getIdLote(), lote.getCantidad());
        return loteGuardado.getIdLote();
    }

    /**
     * Genera un código aleatorio de 'longitud' caracteres usando Base58.
     * para IDs cortos 11 chars (ej: M4x4TJyJ1M5).
     */
    public static String generaCodVerificacionAmigable(int longitud) {
        // Alfabeto Base58 (Sin 0, O, I, l para evitar confusión visual)
        char[] ALFABETO = "123456789ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz".toCharArray();
        int BASE = ALFABETO.length;
        SecureRandom random = new SecureRandom();
        StringBuilder codigo = new StringBuilder();
        for (int i = 0; i < longitud; i++) {
            codigo.append(ALFABETO[random.nextInt(BASE)]);
        }
        return codigo.toString();
    }

    private DiplomaEntity mapDtoToEntity(DiplomaResultDto dto, LoteImpresionEntity lote) {
        DiplomaEntity entity = new DiplomaEntity();
        // ! MECANISMO SERIE : LP 2025 0001461 =>15 caracteres
        entity.setSigla(dto.getSerie().substring(0, 2));
        entity.setGestion(Integer.valueOf(dto.getSerie().substring(3, 7)));
        entity.setSecuencial(Integer.valueOf(dto.getSerie().substring(8).replaceFirst("^0+(?!$)", "")));
        // ! FIN MECANISMO SERIE
        entity.setNumSerie(dto.getSerie());
        entity.setCodigoBarra(dto.getSerie());
        entity.setDepartamento(dto.getDepartamento());
        entity.setEspecialidad(dto.getEspecialidad());
        entity.setNombreCompleto(dto.getNombreCompleto());
        entity.setLugarNacimiento(dto.getLugarNacimiento());
        entity.setFechaNacimiento(dto.getFechaNacimiento());
        entity.setCiudadEmision(dto.getCiudadEmision());
        entity.setDiaEmision(dto.getDiaEmision());
        entity.setMesAnioEmision(dto.getMesAnioEmision());
        entity.setFirma1(dto.getFirma1());
        entity.setCargo1(dto.getCargo1());
        entity.setUrlDiplomaGenerado(dto.getUrlDiplomaGenerado());
        entity.setDiplomaGenerado(dto.getDiplomaGenerado());
        entity.setIdTramite(dto.getIdTramite());
        entity.setLoteImpresion(lote.getIdLote());
        entity.setFechaEmision(new java.util.Date());
        entity.setTipoDiploma("H"); // humanidades
        entity.setCodigoVerificacion(dto.getCodigoVerificacion());
        return entity;
    }

    @Override
    @Transactional
    public String enviarDiplomaFirmaPorCodigoRudeAsync(String codigoRude, String username, String pin) {
        String jobId = "firma-estudiante-" + codigoRude;
        String destination = "/topic/firma-progress/" + username;

        List<DiplomaForSignatureDto> diplomas = tramitesRepository.findDiplomasByCodigoRude(codigoRude);
        if (diplomas.isEmpty()) {
            messagingTemplate.convertAndSend(destination,
                    Map.<String, Object>of("jobId", jobId, "status", "FAILED", "progress", 100,
                            "message", "No se encontro el diploma."));
            return jobId;
        }
        log.info("Enviando WebSocket a {}: {}", destination, "Procesando la firma del diploma.");
        messagingTemplate.convertAndSend(destination,
                Map.<String, Object>of("jobId", jobId, "status", "IN_PROGRESS", "progress", 100,
                        "message", "Procesando la firma del diploma."));

        enviarLoteFirmaDigital(diplomas, jobId, username, pin);

        return jobId;
    }

    @Override
    @Transactional
    public String enviarDiplomasFirmaPorCodigoDistritoAsync(Long codigoDistrito, String username, String pin) {
        String jobId = "firma-distrito-" + codigoDistrito + "-" + UUID.randomUUID().toString().substring(0, 8);
        String destination = "/topic/firma-progress/" + username;

        CompletableFuture.runAsync(() -> {
            log.info("Job [{}]: Iniciando proceso de firma para distrito {}.", jobId, codigoDistrito);
            try {
                // Etapa 1: Buscando diplomas (Progreso 10%)
                log.info("Enviando WebSocket a {}: {}", destination, "Buscando diplomas para firmar...");
                messagingTemplate.convertAndSend(destination,
                        Map.<String, Object>of("jobId", jobId, "status", "IN_PROGRESS",
                                "progress", 10, "message", "Buscando diplomas para firmar..."));

                List<DiplomaForSignatureDto> diplomas = tramitesRepository.findDiplomasByDistrito(codigoDistrito);

                if (diplomas.isEmpty()) {
                    log.warn("Job [{}]: No se encontraron diplomas pendientes de firma para el distrito {}.", jobId,
                            codigoDistrito);
                    messagingTemplate.convertAndSend(destination,
                            Map.<String, Object>of("jobId", jobId, "status", "FAILED", "progress",
                                    100, "message", "No se encontraron diplomas pendientes de firma."));
                    return;
                }

                log.info("Job [{}]: Se encontraron {} diplomas para firmar en el distrito {}.", jobId, diplomas.size(),
                        codigoDistrito);

                // Etapa 2: Enviando a firmar (Progreso 30%)
                log.info("Enviando WebSocket a {}: {}", destination,
                        "Enviando lote al servicio de firma. Esperando respuesta...");
                messagingTemplate.convertAndSend(destination,
                        Map.<String, Object>of("jobId", jobId, "status", "IN_PROGRESS",
                                "progress", 30, "message",
                                "Enviando lote al servicio de firma. Esperando respuesta..."));

                log.info("Job [{}]: Enviando {} diplomas al servicio de firma.", jobId, diplomas.size());
                enviarLoteFirmaDigital(diplomas, jobId, username, pin);

            } catch (Exception e) {
                log.error("Error en el proceso asíncrono de firma para job {}: {}", jobId, e.getMessage(), e);
                messagingTemplate.convertAndSend(destination,
                        Map.<String, Object>of("jobId", jobId, "status", "FAILED", "progress",
                                100, "message", "Error al iniciar el proceso de firma: " + e.getMessage()));
            }
        }, taskExecutor);

        return jobId;
    }

    /**
     * Envia un lote para firmar digitalmente
     */
    private void enviarLoteFirmaDigital(List<DiplomaForSignatureDto> diplomas, String jobId, String username,
            String pin) {
        String urlApi = appConfig.getJacobitus().getApi();
        // Añadimos jobId y username al payload que se envía al servicio externo
        Map<String, Object> payload = Map.of(
                "jobId", jobId,
                "username", username,
                "diplomas", diplomas,
                "pin", pin);
        httpService.executePostRequest(urlApi, "/firmar-lote", payload, new TypeReference<Map<String, Object>>() {
        });
    }

    /**
     * Guarda el resultado de los diplomas firmados
     */
    @Override
    @Transactional
    public void saveSignatureResult(FirmaResultDto signatureResult) {
        Objects.requireNonNull(signatureResult, "El resultado de la firma no puede ser nulo.");

        String jobId = signatureResult.getJobId();
        String username = signatureResult.getUsuarioFirma();
        String destination = "/topic/firma-progress/" + username;

        if (username == null || username.isBlank()) {
            log.error("No se puede notificar el progreso de la firma porque no hay username en el resultado.");
            // Procede sin notificar si no hay a quién
        } else {
            log.info("Enviando WebSocket a {}: {}", destination, "Resultados recibidos. Actualizando base de datos...");
            messagingTemplate.convertAndSend(destination,
                    Map.<String, Object>of("jobId", jobId, "status", "IN_PROGRESS", "progress",
                            70, "message", "Resultados recibidos. Actualizando base de datos..."));
        }

        if (signatureResult.getDiplomas() == null || signatureResult.getDiplomas().isEmpty()) {
            log.warn("Job [{}]: El resultado de la firma no contiene diplomas para procesar.", jobId);
            log.info("Enviando WebSocket a {}: {}", destination,
                    "El servicio de firma no devolvió diplomas procesados.");
            messagingTemplate.convertAndSend(destination,
                    Map.<String, Object>of("jobId", jobId, "status", "FAILED", "progress", 100,
                            "message", "El servicio de firma no devolvió diplomas procesados."));
            return;
        }
        log.info("Job [{}]: Recibidos {} resultados de firma. Iniciando actualización en base de datos.", jobId,
                signatureResult.getDiplomas().size());

        List<String> listaCodigosRude = new ArrayList<>(signatureResult.getDiplomas().size());
        for (DiplomaSignedDto diplomaSigned : signatureResult.getDiplomas()) {
            listaCodigosRude.add(diplomaSigned.getCodigoRude());
            Optional<DiplomaEntity> diplomaOpt = diplomaRepository
                    .findByDiplomaPath(diplomaSigned.getDiplomaGenerado(), diplomaSigned.getIdLote());
            if (diplomaOpt.isEmpty()) {
                log.warn("Job [{}]: Diploma no encontrado con path: {} en lote: {}. Omitiendo...", jobId,
                        diplomaSigned.getDiplomaGenerado(), diplomaSigned.getIdLote());
                continue;
            }
            DiplomaEntity diplomaEntity = diplomaOpt.get();

            diplomaEntity.setUrlDiplomaFirmado(diplomaSigned.getDiplomaFirmado());
            diplomaEntity.setFechaFirma(new java.util.Date());
            diplomaRepository.save(diplomaEntity);
            log.info("Job [{}]: Se actualizó el diploma con número de serie {} con el resultado de la firma.", jobId,
                    diplomaEntity.getNumSerie());
        }

        // * CAMBIO DE ESTADO TRAMITES (diplomas) DG -> DF de generado a firmado
        bandejaService.updateBandejaEstado("DF", "DG", listaCodigosRude);

        // * CAMBIO DE ESTADO LOTE de generado (1) a firmado (2)
        List<Long> listaIdsLote = signatureResult.getDiplomas().stream()
                .map(DiplomaSignedDto::getIdLote)
                .distinct()
                .toList();
        if (!listaIdsLote.isEmpty()) {
            loteImpresionRepository.updateEstadoByIds(listaIdsLote, 2);
        }

        // Etapa Final: Proceso completado (Progreso 100%)
        if (username != null && !username.isBlank()) {
            log.info("Enviando WebSocket a {}: {}", destination,
                    "Proceso de firma finalizado. " + signatureResult.getDiplomas().size() + " diplomas actualizados.");
            messagingTemplate.convertAndSend(destination,
                    Map.<String, Object>of("jobId", jobId, "status", "COMPLETED", "progress", 100, "message",
                            "Proceso de firma finalizado. " + signatureResult.getDiplomas().size()
                                    + " diplomas actualizados."));
            log.info("Job [{}]: Proceso de firma finalizado. Se notificó al usuario {}.", jobId, username);
        }
    }

    @Override
    public Boolean enviarDiplomaVerificadoPorEmail(String documentoIdentidad, LocalDate fechaNacimiento, String email) {
        // 1. Buscar el diploma usando todos los criterios
        Optional<DiplomaEntity> optionalDiploma = tramitesRepository
                .findByDocumentoFechaNacimientoYCorreo(documentoIdentidad, fechaNacimiento, email);

        if (optionalDiploma.isEmpty()) {
            log.warn("No se encontró un diploma firmado para el documentoIdentidad: {}, fechaNacimiento: {}, email: {}",
                    documentoIdentidad, fechaNacimiento, email);
            return false; // No se encontró un diploma o no está firmado
        }

        DiplomaEntity diploma = optionalDiploma.get();
        String signedDiplomaS3Key = diploma.getUrlDiplomaFirmado();

        if (signedDiplomaS3Key == null || signedDiplomaS3Key.isBlank()) {
            log.warn("El diploma encontrado para el documentoIdentidad: {} no tiene una URL de diploma firmado.",
                    documentoIdentidad);
            return false; // El diploma no está disponible para descarga
        }

        // 2. Generar un enlace de descarga temporal (URL firmada)
        String downloadLink = storageService.generateSignedUrl(bucketName, signedDiplomaS3Key, 1); // 1 hora
        if (downloadLink == null || downloadLink.isBlank()) {
            log.warn("No se pudo generar el enlace de descarga (URL vacía) para el diploma: {}", signedDiplomaS3Key);
            return false;
        }

        // 3. Enviar el correo electrónico
        if (email == null || email.isBlank()) {
            log.warn("El email proporcionado es nulo o vacío. No se enviará el correo.");
            return false;
        }

        try {
            String asunto = "Tu Diploma de Bachiller - Serie " + diploma.getNumSerie();
            String cuerpo = emailSender.loadTemplate("diploma_download_email.html")
                    .replace("{{nombreCompleto}}",
                            diploma.getNombreCompleto() != null ? diploma.getNombreCompleto() : "Estimado/a estudiante")
                    .replace("{{numeroSerie}}", diploma.getNumSerie() != null ? diploma.getNumSerie() : "N/A")
                    .replace("{{downloadLink}}", downloadLink);

            emailSender.send(email, asunto, cuerpo); // Línea original
            // emailSender.send("ruchva@gmail.com", asunto, cuerpo); // Línea para pruebas
            log.info("Correo electrónico con enlace de diploma enviado a {} para el diploma serie {}.", email,
                    diploma.getNumSerie());
            return true;
        } catch (Exception e) {
            log.error("Error al enviar el correo electrónico con el diploma a {}: {}", email, e.getMessage(), e);
            return false;
        }
    }

    @Override
    public String descargarZipDiplomasGeneradosAsync(Long idUnidadEducativa, Long idDistrito, String username) {

        String jobId;
        String destination = "/topic/jobs-progress/" + username;
        if (idDistrito == 0L) {
            jobId = "zip-job-ue-" + idUnidadEducativa + "-" + UUID.randomUUID().toString().substring(0, 8);
        } else {
            jobId = "zip-job-distrito-" + idDistrito + "-" + UUID.randomUUID().toString().substring(0, 8);
        }

        CompletableFuture.runAsync(() -> {
            try {
                // Notificación inicial
                JobProgressDto initialProgress = JobProgressDto.builder().jobId(jobId).status("IN_PROGRESS").progress(0)
                        .message("Iniciando proceso...").build();
                log.info("Enviando WebSocket a {}: {}", destination, initialProgress);
                messagingTemplate.convertAndSend(destination, initialProgress);

                List<String> urls = new ArrayList<>();
                Path tempDir = Files.createTempDirectory("diplomas_zip_");
                log.info("Directorio temporal creado para ZIP: {}", tempDir);

                File zipFile = new File(tempDir.toFile(), "diplomas_" + System.currentTimeMillis() + ".zip");

                // 1. Obtener las URLs de los diplomas firmados desde la base de datos
                if (idDistrito == 0L) {
                    urls = diplomaRepository.findUrlDiplomasFirmadosByUnidadEducativa((long) idUnidadEducativa);
                    if (urls.isEmpty()) {
                        messagingTemplate.convertAndSend(destination,
                                JobProgressDto.builder().jobId(jobId).status("COMPLETED").progress(100)
                                        .message("No se encontraron diplomas firmados de la UE para descargar.")
                                        .build()); // No se encontraron diplomas firmados de la UE para descargar.
                        log.info("Enviando WebSocket a {}: {}", destination,
                                "No se encontraron diplomas firmados de la UE para descargar.");
                        return;
                    }
                } else {
                    urls = diplomaRepository.findUrlDiplomasFirmadosByDistrito((long) idDistrito);
                    if (urls.isEmpty()) {
                        log.info("Enviando WebSocket a {}: {}", destination,
                                "No se encontraron diplomas firmados del Distrito para descargar.");
                        messagingTemplate.convertAndSend(destination,
                                JobProgressDto.builder().jobId(jobId).status("COMPLETED").progress(100)
                                        .message("No se encontraron diplomas firmados del Distrito para descargar.")
                                        .build());
                        return;
                    }
                }

                int totalFiles = urls.size();
                int filesProcessed = 0;

                for (String key : urls) {
                    try {
                        // 2. Descargar cada archivo manteniendo su estructura de carpetas
                        Path destinationPath = tempDir.resolve(key);
                        Files.createDirectories(destinationPath.getParent());
                        File destino = destinationPath.toFile();
                        storageService.downloadToFile("diplomas", key, destino);
                        filesProcessed++;

                        // Notificar progreso
                        int progress = (int) (((double) filesProcessed / totalFiles) * 90); // 10% zipeado y subida
                        JobProgressDto downloadProgress = JobProgressDto.builder().jobId(jobId).status("IN_PROGRESS")
                                .progress(progress)
                                .message("Descargando diploma " + filesProcessed + " de " + totalFiles).build();
                        log.info("Enviando WebSocket a {}: {}", destination, downloadProgress);
                        messagingTemplate.convertAndSend(destination, downloadProgress);
                    } catch (Exception e) {
                        log.warn("Error al descargar diploma {}: {}", key, e.getMessage());
                    }
                }

                ZipUtils.zipDirectory(tempDir, zipFile);
                log.info("Archivos zipeados en: {}", zipFile.getAbsolutePath());

                JobProgressDto zippingProgress = JobProgressDto.builder().jobId(jobId).status("IN_PROGRESS")
                        .progress(95).message("Comprimiendo archivos...").build();
                log.info("Enviando WebSocket a {}: {}", destination, zippingProgress);
                messagingTemplate.convertAndSend(destination, zippingProgress);

                log.info("Subiendo archivo ZIP a S3...");

                String s3Key = "exports/zip/" + idUnidadEducativa + "/" + LocalDate.now() + "/" + zipFile.getName();
                String url = storageService.uploadFile("diplomas", zipFile.getAbsolutePath(), s3Key);

                // Notificación final de éxito
                messagingTemplate.convertAndSend(destination,
                        JobProgressDto.builder().jobId(jobId).status("COMPLETED").progress(100)
                                .message("Archivo ZIP generado y listo para descargar.").fileUrl(url).build());
                log.info("Enviando WebSocket a {}: {}", destination,
                        "Archivo ZIP generado y listo para descargar. URL: " + url);

                try {
                    Files.deleteIfExists(zipFile.toPath());
                } catch (Exception ignore) {
                }

            } catch (Exception e) {
                log.error("Error generando ZIP de diplomas para job {}: {}", jobId, e.getMessage(), e);
                log.info("Enviando WebSocket a {}: {}", destination,
                        "Error al generar el archivo ZIP: " + e.getMessage());
                messagingTemplate.convertAndSend(destination,
                        JobProgressDto.builder().jobId(jobId).status("FAILED").progress(0)
                                .message("Error al generar el archivo ZIP: " + e.getMessage()).build());
            }
        }, taskExecutor);

        return jobId;
    }

    @Override
    public String generarCertificacionPorDistritoAsync(Long codigoDistrito, String username) {

        String jobId = "pdf-cert-distrito-" + codigoDistrito + "-" + UUID.randomUUID().toString().substring(0, 6);
        String destination = "/topic/pdf-cert-progress/" + username;

        CompletableFuture.runAsync(() -> {
            try {
                // 1. Notificar inicio
                log.info("Job [{}]: Iniciando generación de certificación para distrito {}", jobId, codigoDistrito);
                messagingTemplate.convertAndSend(destination,
                        Map.<String, Object>of("jobId", jobId, "status", "IN_PROGRESS", "progress", 5,
                                "message", "Iniciando generación de reporte..."));

                // 2. Obtener datos
                List<DiplomaCertificacionDto> data = diplomaRepository
                        .findDiplomaCertificacionByDistrito(codigoDistrito);

                if (data.isEmpty()) {
                    log.warn("Job [{}]: No se encontraron datos para el distrito {}", jobId, codigoDistrito);
                    messagingTemplate.convertAndSend(destination,
                            Map.<String, Object>of("jobId", jobId, "status", "COMPLETED", "progress", 100,
                                    "message", "No se encontraron datos para generar el reporte."));
                    return;
                }

                messagingTemplate.convertAndSend(destination,
                        Map.<String, Object>of("jobId", jobId, "status", "IN_PROGRESS", "progress", 20,
                                "message", "Datos obtenidos. Procesando " + data.size() + " registros..."));

                // 3. Preparar datos para JasperReports
                // El reporte espera Strings para fechas y booleanos, así que mapeamos
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
                List<Map<String, Object>> reportData = data.stream().map(dto -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("rude", dto.getRude());
                    map.put("cedulaIdentidad", dto.getCedulaIdentidad());
                    map.put("apellidoPaterno", dto.getApellidoPaterno());
                    map.put("apellidoMaterno", dto.getApellidoMaterno());
                    map.put("nombres", dto.getNombres());
                    map.put("fechaNacimiento",
                            dto.getFechaNacimiento() != null ? sdf.format(dto.getFechaNacimiento()) : "");
                    map.put("departamento", dto.getDepartamento());
                    map.put("provincia", dto.getProvincia());
                    map.put("localidad", dto.getLocalidad());
                    map.put("contrastado", Boolean.TRUE.equals(dto.getContrastado()) ? "SI" : "NO");
                    map.put("codigoCertificacion", dto.getCodigoCertificacion());
                    return map;
                }).toList();

                // 4. Cargar y compilar reporte
                InputStream reportStream = getClass().getResourceAsStream("/reports/cod-certificacion.jrxml");
                if (reportStream == null) {
                    throw new RuntimeException(
                            "No se encontró el archivo de reporte: /reports/cod-certificacion.jrxml");
                }
                JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

                // Parámetros
                Map<String, Object> parameters = new HashMap<>();
                // Asumimos que la gestión es la misma para todos o tomamos la del primero
                parameters.put("gestion",
                        data.get(0).getGestion() != null ? String.valueOf(data.get(0).getGestion()) : "2025");

                JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(reportData);

                messagingTemplate.convertAndSend(destination,
                        Map.<String, Object>of("jobId", jobId, "status", "IN_PROGRESS", "progress", 50,
                                "message", "Generando PDF..."));

                // 5. Llenar reporte
                JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);

                // 6. Exportar a PDF temporal
                Path tempFile = Files.createTempFile("certificacion_distrito_" + codigoDistrito + "_", ".pdf");
                try (FileOutputStream fos = new FileOutputStream(tempFile.toFile())) {
                    JasperExportManager.exportReportToPdfStream(jasperPrint, fos);
                }

                messagingTemplate.convertAndSend(destination,
                        Map.<String, Object>of("jobId", jobId, "status", "IN_PROGRESS", "progress", 80,
                                "message", "Subiendo archivo a la nube..."));

                // 7. Subir a S3
                String s3Key = "exports/certificaciones/" + codigoDistrito + "/" + LocalDate.now() + "/"
                        + tempFile.getFileName().toString();
                String fileUrl = storageService.uploadFile("diplomas", tempFile.toAbsolutePath().toString(), s3Key);

                // 8. Finalizar
                log.info("Job [{}]: Reporte generado exitosamente. URL: {}", jobId, fileUrl);
                messagingTemplate.convertAndSend(destination,
                        Map.<String, Object>of("jobId", jobId, "status", "COMPLETED", "progress", 100,
                                "message", "Reporte generado exitosamente.",
                                "fileUrl", fileUrl));

                // Limpieza
                Files.deleteIfExists(tempFile);

            } catch (Exception e) {
                log.error("Error generando certificación para job {}: {}", jobId, e.getMessage(), e);
                messagingTemplate.convertAndSend(destination,
                        Map.<String, Object>of("jobId", jobId, "status", "FAILED", "progress", 100,
                                "message", "Error al generar el reporte: " + e.getMessage()));
            }
        }, taskExecutor);

        return jobId;
    }
}
