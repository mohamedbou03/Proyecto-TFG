package com.example.tfg.service.Albaran;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class StorageService {

    @Value("${storage.location}")
    private String storageLocation;

    public String guardarArchivo(MultipartFile archivo, String nAlbaran) {
        try {
            // 1. Asegurarnos de que la carpeta existe
            Path root = Paths.get(storageLocation);
            if (!Files.exists(root)) {
                Files.createDirectories(root);
            }

            // 2. Limpiar el nombre del albarán para que sea un nombre de archivo válido
            //   Quitamos espacios y caracteres raros
            String nombreLimpio = nAlbaran.replaceAll("[^a-zA-Z0-9.-]", "_");
            String nombreArchivo = nombreLimpio + ".pdf";

            // 3. Si el archivo ya existe, le añadimos un sufijo único para no sobreescribir
            Path destino = root.resolve(nombreArchivo);
            if (Files.exists(destino)) {
                nombreArchivo = nombreLimpio + "_" + UUID.randomUUID().toString().substring(0, 5) + ".pdf";
                destino = root.resolve(nombreArchivo);
            }

            // 4. Copiar el archivo físico
            Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);

            // 5. Devolvemos solo el nombre del archivo para guardarlo en 'direccionAlbaran'
            return nombreArchivo;

        } catch (IOException e) {
            throw new RuntimeException("Error al guardar el PDF del albarán: " + e.getMessage());
        }
    }
}