package com.yepeto.common;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FileStorageService {

    private static final Map<String, String> TIPOS = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png",
            "image/webp", "webp");

    private final Path root;

    public FileStorageService(@Value("${app.uploads-dir:uploads}") String dir) throws IOException {
        this.root = Paths.get(dir).toAbsolutePath().normalize();
        Files.createDirectories(root);
    }

    public Path getRoot() {
        return root;
    }

    /** Guarda la imagen y devuelve la ruta pública, por ejemplo /uploads/productos/abc.jpg */
    public String guardarImagen(MultipartFile archivo, String subcarpeta) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selecciona una imagen");
        }
        String ext = TIPOS.get(archivo.getContentType());
        if (ext == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Formato no permitido. Usa JPG, PNG o WEBP");
        }
        try {
            Path carpeta = root.resolve(subcarpeta).normalize();
            Files.createDirectories(carpeta);
            String nombre = UUID.randomUUID() + "." + ext;
            Files.copy(archivo.getInputStream(), carpeta.resolve(nombre));
            return "/uploads/" + subcarpeta + "/" + nombre;
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo guardar la imagen");
        }
    }

    public void borrar(String ruta) {
        if (ruta == null || !ruta.startsWith("/uploads/")) return;
        try {
            Path destino = root.resolve(ruta.substring("/uploads/".length())).normalize();
            if (destino.startsWith(root)) {
                Files.deleteIfExists(destino);
            }
        } catch (IOException ignorado) {
            // si no se puede borrar el archivo, no se bloquea la operación
        }
    }
}