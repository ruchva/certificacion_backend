package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.storage;

import java.io.File;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.minedu.planificacion.diploma.certificacion_backend.application.services.StorageService;
import com.minedu.planificacion.diploma.certificacion_backend.infrastructure.config.AppConfig;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

@Service
public class S3StorageService implements StorageService {

    private static final Logger logger = LoggerFactory.getLogger(S3StorageService.class);
    private static final int DEFAULT_EXPIRATION_HOURS = 1;

    private final AppConfig appConfig;

    public S3StorageService(AppConfig appConfig) {
        this.appConfig = appConfig;
    }

    private S3Client createS3Client() {
        AppConfig.S3Config s3Config = appConfig.getS3();

        logger.debug("Creando cliente S3 - endpoint: {}, región: {}, bucket: {}",
                s3Config.getEndpoint(), s3Config.getRegion(), s3Config.getBucketName());

        AwsBasicCredentials credentials = AwsBasicCredentials.create(
                s3Config.getAccessKey(),
                s3Config.getSecretKey());

        S3Configuration serviceConfig = S3Configuration.builder()
                .chunkedEncodingEnabled(false)
                .build();

        return S3Client.builder()
                .region(Region.of(s3Config.getRegion()))
                .endpointOverride(URI.create(s3Config.getEndpoint()))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .forcePathStyle(true)
                .serviceConfiguration(serviceConfig)
                .build();
    }

    @Override
    public String uploadFile(String bucketName, String filePath, String s3Key) {
        try {
            if (filePath == null || filePath.trim().isEmpty()) {
                throw new IllegalArgumentException("La ruta del archivo no puede ser nula o vacía");
            }
            if (s3Key == null || s3Key.trim().isEmpty()) {
                throw new IllegalArgumentException("La clave S3 no puede ser nula o vacía");
            }

            File file = new File(filePath);
            if (!file.exists()) {
                throw new IllegalArgumentException("El archivo no existe: " + filePath);
            }
            if (!file.canRead()) {
                throw new IllegalArgumentException("No se puede leer el archivo: " + filePath);
            }

            String targetBucket = (bucketName != null && !bucketName.trim().isEmpty())
                    ? bucketName
                    : appConfig.getS3().getBucketName();

            logger.info("Subiendo PDF: {} al bucket: {} con clave: {}", filePath, targetBucket, s3Key);

            return uploadFile(targetBucket, file, s3Key);

        } catch (Exception e) {
            logger.error("Error al subir PDF: {}", e.getMessage(), e);
            return "Error al subir PDF: " + e.getMessage();
        }
    }

    @SuppressWarnings("null")
    @Override
    public String uploadFile(String bucketName, File file, String s3Key) {
        try (S3Client s3Client = createS3Client()) {
            if (file == null || !file.exists()) {
                throw new IllegalArgumentException("El archivo no puede ser nulo o no existir");
            }
            if (s3Key == null || s3Key.trim().isEmpty()) {
                throw new IllegalArgumentException("La clave S3 no puede ser nula o vacía");
            }
            if (bucketName == null || bucketName.trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre del bucket no puede ser nulo o vacío");
            }

            createFolderStructure(s3Client, bucketName, s3Key);

            PutObjectRequest putRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(s3Key)
                    .build();

            RequestBody requestBody = RequestBody.fromFile(file);
            s3Client.putObject(putRequest, requestBody);

            logger.info("Archivo subido exitosamente: {} al bucket: {} con clave: {}",
                    file.getName(), bucketName, s3Key);

            return generateSignedUrl(bucketName, s3Key, DEFAULT_EXPIRATION_HOURS);

        } catch (Exception e) {
            logger.error("Error al subir archivo '{}' al bucket '{}' con clave '{}': {}",
                    file.getName(), bucketName, s3Key, e.getMessage(), e);
            return "Error al subir archivo: " + e.getMessage();
        }
    }

    @Override
    public String generateSignedUrl(String bucketName, String s3Key, int expirationHours) {
        try (S3Client s3Client = createS3Client(); S3Presigner presigner = signedUrl()) {
            if (bucketName == null || bucketName.trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre del bucket no puede ser nulo o vacío");
            }
            if (s3Key == null || s3Key.trim().isEmpty()) {
                throw new IllegalArgumentException("La clave S3 no puede ser nula o vacía");
            }
            if (expirationHours <= 0) {
                expirationHours = DEFAULT_EXPIRATION_HOURS;
            }

            try {
                s3Client.headObject(HeadObjectRequest.builder().bucket(bucketName).key(s3Key).build());
            } catch (Exception e) {
                logger.error("Error verificando existencia del archivo S3 '{}': {}", s3Key, e.getMessage());
                throw new IllegalArgumentException(
                        "El archivo no existe en S3 o no se puede acceder: " + s3Key + ". Error: " + e.getMessage(), e);
            }

            Duration expiration = Duration.ofHours(expirationHours);

            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(expiration)
                    .getObjectRequest(builder -> builder.bucket(bucketName).key(s3Key))
                    .build();

            PresignedGetObjectRequest presignedRequest = presigner.presignGetObject(presignRequest);
            String url = presignedRequest.url().toString();

            logger.info("URL firmada generada para: {} en bucket: {}, expira en {} horas",
                    s3Key, bucketName, expirationHours);

            return url;

        } catch (Exception e) {
            logger.error("Error al generar URL firmada: {}", e.getMessage(), e);
            return "";
        }
    }

    private S3Presigner signedUrl() {
        AppConfig.S3Config s3Config = appConfig.getS3();

        logger.debug("Creando presigner S3 - endpoint: {}, región: {}",
                s3Config.getEndpoint(), s3Config.getRegion());

        AwsBasicCredentials credentials = AwsBasicCredentials.create(
                s3Config.getAccessKey(),
                s3Config.getSecretKey());

        return S3Presigner.builder()
                .region(Region.of(s3Config.getRegion()))
                .endpointOverride(URI.create(s3Config.getEndpoint()))
                .credentialsProvider(StaticCredentialsProvider.create(credentials))
                .build();
    }

    /*
     * Crea la estructura de carpetas en S3 si no existe
     *
     */
    private void createFolderStructure(S3Client s3Client, String bucketName, String s3Key) {
        try {
            String directory = s3Key.contains("/") ? s3Key.substring(0, s3Key.lastIndexOf("/")) : "";

            if (!directory.isEmpty()) {
                String folderKey = directory + "/";
                try {
                    s3Client.headObject(HeadObjectRequest.builder().bucket(bucketName).key(folderKey).build());
                    logger.debug("Carpeta ya existe en S3: {}", folderKey);
                } catch (Exception e) {
                    // Crear carpeta "vacia" para mantener la estructura
                    s3Client.putObject(
                            PutObjectRequest.builder().bucket(bucketName).key(folderKey).build(),
                            RequestBody.fromString(""));
                    logger.debug("Carpeta creada en S3: {}", folderKey);
                }
            }
        } catch (Exception e) {
            logger.warn("Error al crear estructura de carpetas para '{}': {}", s3Key, e.getMessage());
        }
    }

    /*
     * Verifica si un archivo existe en S3
     *
     * @param s3Key
     *
     * @return boolean
     */
    @Override
    public boolean checkFileExist(String s3Key) {
        S3Client s3Client = createS3Client();
        try {
            HeadObjectRequest headObjectRequest = HeadObjectRequest.builder()
                    .bucket(appConfig.getS3().getBucketName())
                    .key(s3Key)
                    .build();
            s3Client.headObject(headObjectRequest);
            return true;
        } catch (Exception e) {
            logger.error("Error al verificar archivo {} en bucket {}: {}", s3Key, appConfig.getS3().getBucketName(),
                    e.getMessage());
            return false;
        }
    }

    @Override
    public File downloadToFile(String bucketName, String s3Key, File destination) {
        try (S3Client s3Client = createS3Client()) {

            GetObjectRequest getRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(s3Key)
                    .build();

            byte[] bytes = s3Client.getObject(getRequest,
                    ResponseTransformer.toBytes()).asByteArray();

            if (bytes == null || bytes.length == 0) {
                throw new RuntimeException("El archivo recibido desde S3 está vacío o corrupto.");
            }

            String asText = new String(bytes, StandardCharsets.UTF_8);
            if (asText.startsWith("<Error>") || asText.contains("<Code>")) {
                logger.error("MinIO devolvió un XML de error en lugar del archivo {}: {}", s3Key, asText);
                throw new RuntimeException("MinIO devolvió error en vez del archivo.");
            }

            Files.write(destination.toPath(), bytes);

            if (!destination.exists() || destination.length() == 0) {
                throw new RuntimeException("El archivo fue guardado pero quedó vacío. Descarga fallida.");
            }

            logger.info("Archivo '{}' descargado correctamente desde S3 ({} bytes)",
                    destination.getAbsolutePath(), destination.length());

            return destination;

        } catch (Exception e) {
            logger.error("Error al descargar archivo desde bucket='{}', key='{}': {}",
                    bucketName, s3Key, e.getMessage(), e);
            throw new RuntimeException("No se pudo descargar el archivo desde S3: " + e.getMessage(), e);
        }
    }
}
