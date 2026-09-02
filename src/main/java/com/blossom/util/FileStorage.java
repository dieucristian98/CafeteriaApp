package com.blossom.util;

import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

// Clase de utilidad para guardar las imágenes que sube desde el panel admin en un directorio persistente.
public final class FileStorage {

    private static final String CARPETA_PUBLICA = "uploads";

    private FileStorage() {
    }

    public static String directorioBase() {
        String dir = System.getenv("UPLOAD_DIR");
        if (dir == null || dir.isBlank()) {
            dir = System.getProperty("java.io.tmpdir") + "/blossom-uploads";
        }
        return dir;
    }

    public static String guardar(Part part) throws IOException {
        if (part == null || part.getSize() <= 0) {
            return null;
        }
        String nombreOriginal = obtenerNombreArchivo(part);
        String extension = "";
        int puntoIdx = nombreOriginal.lastIndexOf('.');
        if (puntoIdx >= 0) {
            extension = nombreOriginal.substring(puntoIdx).toLowerCase();
        }
        String nombreArchivo = UUID.randomUUID().toString().substring(0, 8) + extension;

        Path carpeta = Paths.get(directorioBase());
        Files.createDirectories(carpeta);
        Path destino = carpeta.resolve(nombreArchivo);

        try (InputStream in = part.getInputStream();
             OutputStream out = Files.newOutputStream(destino)) {
            in.transferTo(out);
        }

        return CARPETA_PUBLICA + "/" + nombreArchivo;
    }

    public static void eliminarSiEsSubida(String rutaImagen) {
        if (rutaImagen == null || !rutaImagen.startsWith(CARPETA_PUBLICA + "/")) {
            return;
        }
        String nombreArchivo = rutaImagen.substring((CARPETA_PUBLICA + "/").length());
        try {
            Files.deleteIfExists(Paths.get(directorioBase()).resolve(nombreArchivo));
        } catch (IOException ignored) {
        }
    }

    private static String obtenerNombreArchivo(Part part) {
        String header = part.getHeader("content-disposition");
        if (header != null) {
            for (String token : header.split(";")) {
                token = token.trim();
                if (token.startsWith("filename")) {
                    String valor = token.substring(token.indexOf('=') + 1).trim().replace("\"", "");
                    if (!valor.isBlank()) {
                        return valor;
                    }
                }
            }
        }
        return "archivo";
    }
}