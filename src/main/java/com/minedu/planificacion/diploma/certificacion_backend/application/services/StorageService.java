package com.minedu.planificacion.diploma.certificacion_backend.application.services;

import java.io.File;

public interface StorageService {

    /**
     * Sube un archivo PDF al bucket de almacenamiento.
     *
     * @param bucketName nombre del bucket o contenedor de destino
     * @param filePath   ruta local del archivo a subir
     * @param s3Key      clave (key) bajo la cual se almacenará el archivo en el
     *                   bucket
     * @return URL firmada del archivo subido o mensaje de error
     */
    String uploadFile(String bucketName, String filePath, String s3Key);

    /**
     * Genera una URL firmada temporal para acceder a un archivo en el bucket.
     *
     * @param bucketName      nombre del bucket
     * @param s3Key           clave (key) del archivo en el bucket
     * @param expirationHours cantidad de horas que la URL será válida
     * @return URL firmada lista para usar
     */
    String generateSignedUrl(String bucketName, String s3Key, int expirationHours);

    /**
     * Verifica si un archivo existe en el almacenamiento.
     *
     * @param s3Key clave (key) del archivo a verificar
     * @return true si el archivo existe; false en caso contrario
     */
    boolean checkFileExist(String s3Key);

    /**
     * Descarga un objeto de S3 a un archivo local temporal.
     */
    File downloadToFile(String bucketName, String s3Key, File destination);

    /**
     * Sube un archivo a un bucket de almacenamiento.
     *
     * @param bucketName nombre del bucket o contenedor de destino
     * @param file       archivo a subir
     * @param s3Key      clave (key) bajo la cual se almacenará el archivo en el
     *                   bucket
     * @return URL firmada del archivo subido o mensaje de error
     */
    String uploadFile(String bucketName, File file, String s3Key);
}
