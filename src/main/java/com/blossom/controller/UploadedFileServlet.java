package com.blossom.controller;

import com.blossom.util.FileStorage;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

// Controlador para que los archivos que el panel admin sube a un directorio persistente FUERA del WAR
@WebServlet("/uploads/*")
public class UploadedFileServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String pathInfo = request.getPathInfo();
        if (pathInfo == null || pathInfo.equals("/")) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String nombreArchivo = Paths.get(pathInfo).getFileName().toString();
        Path archivo = Paths.get(FileStorage.directorioBase()).resolve(nombreArchivo).normalize();

        if (!archivo.startsWith(Paths.get(FileStorage.directorioBase())) || !Files.exists(archivo)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        String contentType = getServletContext().getMimeType(archivo.toString());
        response.setContentType(contentType != null ? contentType : "application/octet-stream");
        response.setHeader("Cache-Control", "public, max-age=86400");
        Files.copy(archivo, response.getOutputStream());
    }
}