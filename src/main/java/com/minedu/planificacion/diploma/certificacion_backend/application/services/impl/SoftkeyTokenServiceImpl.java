package com.minedu.planificacion.diploma.certificacion_backend.application.services.impl;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.UnrecoverableKeyException;
import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.SoftkeyTokenService;
import com.minedu.planificacion.diploma.certificacion_backend.application.services.StorageService;
import com.minedu.planificacion.diploma.certificacion_backend.domain.models.SoftkeyTokenModel;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.repositories.SoftkeyTokenRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class SoftkeyTokenServiceImpl implements SoftkeyTokenService {

    private final StorageService storageService;
    private final SoftkeyTokenRepository softkeyTokenRepository;

    @Value("${app.tokens.bucket:tokens}")
    private String tokensBucket;

    @SuppressWarnings("null")
    @Override
    @Transactional
    public SoftkeyTokenModel subirToken(String username, Integer idDepartamento, MultipartFile archivo) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        }
        if (idDepartamento == null) {
            throw new IllegalArgumentException("El id_departamento es obligatorio.");
        }
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Debe adjuntar un archivo .p12 válido.");
        }

        String originalFilename = archivo.getOriginalFilename();
        if (originalFilename == null || !originalFilename.toLowerCase(Locale.ROOT).endsWith(".p12")) {
            throw new IllegalArgumentException("Solo se permiten archivos con extensión .p12");
        }

        String normalizedUsername = normalizeUsername(username);
        String objectKey = normalizedUsername + ".p12";

        Path temporal = null;
        try {
            temporal = Files.createTempFile("softkey-" + normalizedUsername + "-", ".p12");
            archivo.transferTo(temporal);

            storageService.uploadFile(tokensBucket, temporal.toFile(), objectKey);

            SoftkeyTokenModel saved = softkeyTokenRepository.upsert(normalizedUsername, idDepartamento, objectKey);
            log.info("Softkey para el usuario {} almacenado en {}", normalizedUsername, objectKey);
            return saved;
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo procesar el archivo .p12", ex);
        } finally {
            deleteIfExists(temporal);
        }
    }

    @Override
    public boolean verificarPin(String username, String pin) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        }
        if (pin == null || pin.isBlank()) {
            throw new IllegalArgumentException("El PIN es obligatorio.");
        }

        String normalizedUsername = normalizeUsername(username);
        SoftkeyTokenModel registro = softkeyTokenRepository.findByUsername(normalizedUsername)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe un archivo configurado para el usuario especificado."));

        Path temporal = null;
        try {
            temporal = Files.createTempFile("softkey-verify-" + normalizedUsername + "-", ".p12");
            File destino = temporal.toFile();
            storageService.downloadToFile(tokensBucket, registro.getFilePath(), destino);

            boolean valido = puedeAbrirseKeystore(destino, pin);
            if (valido) {
                log.info("PIN validado correctamente para el usuario {}", normalizedUsername);
            }
            return valido;
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo descargar temporalmente el archivo desde el storage.", ex);
        } finally {
            deleteIfExists(temporal);
        }
    }

    private boolean puedeAbrirseKeystore(File archivo, String pin) {
        try (InputStream inputStream = Files.newInputStream(archivo.toPath())) {
            KeyStore keyStore = KeyStore.getInstance("PKCS12");
            keyStore.load(inputStream, pin.toCharArray());
            return true;
        } catch (IOException ioException) {
            if (ioException.getCause() instanceof UnrecoverableKeyException
                    || mensajePinIncorrecto(ioException.getMessage())) {
                log.warn("PIN inválido para el archivo {}", archivo.getName());
                return false;
            }
            throw new IllegalStateException("Error al leer el archivo .p12", ioException);
        } catch (GeneralSecurityException securityException) {
            throw new IllegalStateException("No se pudo inicializar el keystore .p12", securityException);
        }
    }

    private boolean mensajePinIncorrecto(String mensaje) {
        if (mensaje == null) {
            return false;
        }
        return mensaje.toLowerCase(Locale.ROOT).contains("password was incorrect");
    }

    private void deleteIfExists(Path temporal) {
        if (temporal == null) {
            return;
        }
        try {
            Files.deleteIfExists(temporal);
        } catch (IOException ex) {
            log.warn("No se pudo eliminar el archivo temporal {}", temporal, ex);
        }
    }

    private String normalizeUsername(String username) {
        return username.trim().toUpperCase(Locale.ROOT);
    }
}
