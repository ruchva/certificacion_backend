package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import lombok.Data;

/**
 * Configuración de la aplicación
 */
@Configuration
@Data
@Validated
@ConfigurationProperties(prefix = "app")
public class AppConfig {
    private String token;
    private String urlApi;
    private String uriStorage;
    private String accessKey;
    private String secretKey;

    private S3Config s3 = new S3Config();
    private DiplomasConfig diplomas = new DiplomasConfig();
    private DocumentosConfig documentos = new DocumentosConfig();
    private JacobitusConfig jacobitus = new JacobitusConfig();

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUrlApi() {
        return urlApi;
    }

    public void setUrlApi(String urlApi) {
        this.urlApi = urlApi;
    }

    public String getUriStorage() {
        return uriStorage;
    }

    public void setUriStorage(String uriStorage) {
        this.uriStorage = uriStorage;
    }

    public String getAccessKey() {
        return accessKey;
    }

    public void setAccessKey(String accessKey) {
        this.accessKey = accessKey;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public S3Config getS3() {
        return s3;
    }

    public void setS3(S3Config s3) {
        this.s3 = s3;
    }

    public DiplomasConfig getDiplomas() {
        return diplomas;
    }

    public void setDiplomas(DiplomasConfig diplomas) {
        this.diplomas = diplomas;
    }

    public DocumentosConfig getDocumentos() {
        return documentos;
    }

    public void setDocumentos(DocumentosConfig documentos) {
        this.documentos = documentos;
    }

    public JacobitusConfig getJacobitus() {
        return jacobitus;
    }

    public void setJacobitus(JacobitusConfig jacobitus) {
        this.jacobitus = jacobitus;
    }

    /**
     * Configuración S3
     */
    public static class S3Config {
        private String accessKey;
        private String secretKey;
        private String endpoint;
        private String region = "us-east-1";
        private String bucketName = "diplomas";

        public String getAccessKey() {
            return accessKey;
        }

        public void setAccessKey(String accessKey) {
            this.accessKey = accessKey;
        }

        public String getSecretKey() {
            return secretKey;
        }

        public void setSecretKey(String secretKey) {
            this.secretKey = secretKey;
        }

        public String getEndpoint() {
            return endpoint;
        }

        public void setEndpoint(String endpoint) {
            this.endpoint = endpoint;
        }

        public String getRegion() {
            return region;
        }

        public void setRegion(String region) {
            this.region = region;
        }

        public String getBucketName() {
            return bucketName;
        }

        public void setBucketName(String bucketName) {
            this.bucketName = bucketName;
        }
    }

    public static class DiplomasConfig {
        private String api;

        public String getApi() {
            return api;
        }

        public void setApi(String api) {
            this.api = api;
        }
    }

    public static class DocumentosConfig {
        private String api;

        public String getApi() {
            return api;
        }

        public void setApi(String api) {
            this.api = api;
        }
    }

    public static class JacobitusConfig {
        private String api;
        private String username;
        private String password;

        public String getApi() {
            return api;
        }

        public void setApi(String api) {
            this.api = api;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
