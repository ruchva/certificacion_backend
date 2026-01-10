package com.minedu.planificacion.diploma.certificacion_backend.shared;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ZipUtils {

    private static final Logger log = LoggerFactory.getLogger(ZipUtils.class);

    private ZipUtils() {
    }

    /**
     * Comprime una lista de archivos en un ZIP temporal.
     *
     * @param files   lista de archivos a incluir en el ZIP
     * @param zipFile destino final del archivo ZIP
     * @throws IOException si ocurre un error al escribir el ZIP
     */
    public static void zipFiles(List<Path> files, File zipFile) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))) {
            for (Path file : files) {
                if (Files.isRegularFile(file)) {
                    String entryName = file.getFileName().toString();
                    zos.putNextEntry(new ZipEntry(entryName));
                    Files.copy(file, zos);
                    zos.closeEntry();
                }
            }
        }
        log.info("ZIP creado exitosamente en {}", zipFile.getAbsolutePath());
    }

    /**
     * Comprime todos los archivos dentro de un directorio.
     *
     * @param directory directorio raíz
     * @param zipFile   archivo ZIP destino
     * @throws IOException si ocurre un error al comprimir
     */
    public static void zipDirectory(Path directory, File zipFile) throws IOException {
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFile))) {
            Files.walk(directory)
                    .filter(Files::isRegularFile)
                    .filter(p -> !p.toString().toLowerCase().endsWith(".zip"))
                    .forEach(p -> {
                        try {
                            String entryName = directory.relativize(p).toString().replace('\\', '/');
                            zos.putNextEntry(new ZipEntry(entryName));
                            Files.copy(p, zos);
                            zos.closeEntry();
                        } catch (Exception e) {
                            log.warn("No se pudo agregar al ZIP {}: {}", p, e.getMessage());
                        }
                    });
        }
        log.info("ZIP generado desde carpeta {}", directory);
    }
}
