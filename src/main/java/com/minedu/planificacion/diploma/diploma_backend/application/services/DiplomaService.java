package com.minedu.planificacion.diploma.diploma_backend.application.services;

import java.time.LocalDate;
import java.util.List;

import com.minedu.planificacion.diploma.diploma_backend.application.dto.DiplomaGenerateDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.DistritoDiplomasResumenDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.FirmaResultDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.WorkerRequestDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.WorkerResultDto;
import com.minedu.planificacion.diploma.diploma_backend.application.dto.WorkerResultDto.LoteInfo;
import com.minedu.planificacion.diploma.diploma_backend.infrastructure.persistence.entities.DepartamentosEntity;

public interface DiplomaService {

    List<DiplomaGenerateDto> getDatosDiplomaByCodigoRude(String codigoRude);

    List<DiplomaGenerateDto> getDatosDiplomaByCodigoSieUE(Long codigoSieUE);

    List<DiplomaGenerateDto> getDatosDiplomaByCodigoSieUEParalelo(Long codigoSieUE, String paralelo);

    List<DiplomaGenerateDto> getDatosDiplomaByDistrito(Long distrito);

    List<DiplomaGenerateDto> getDatosDiplomaByDistritoCodigoSieUE(Long distrito, Long codigoSieUE);

    void requestGenerateDiplomaSync(WorkerRequestDto data); // Se mantiene para el método por codigoRude

    String initiateMassiveDiplomaGenerationAsync(WorkerRequestDto data, String username); // Nuevo método asíncrono

    void saveWorkerResult(WorkerResultDto workerResult);

    DepartamentosEntity getDepartamentoByDistrito(Long idDistrito);

    void saveSignatureResult(FirmaResultDto signatureResult);

    String descargarZipDiplomasGeneradosAsync(Long idUnidadEducativa, Long idDistrito, String username);

    String enviarDiplomaFirmaPorCodigoRudeAsync(String codigoRude, String username, String pin);

    String enviarDiplomasFirmaPorCodigoDistritoAsync(Long codigoDistrito, String username, String pin);

    DistritoDiplomasResumenDto obtenerResumenDiplomasPorDistrito(Long idDistrito);

    Boolean enviarDiplomaVerificadoPorEmail(String documentoIdentidad, LocalDate fechaNacimiento, String email);

    String generarCertificacionPorDistritoAsync(Long codigoDistrito, String username);

    Long createLoteImpresion(LoteInfo loteInfo);
}
