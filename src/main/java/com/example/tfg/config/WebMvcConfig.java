package com.example.tfg.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    // Extraemos la ruta del application.properties
    // Si no existe, por defecto usa la ruta que me pasaste
    @Value("${storage.location:C:/Users/mohag/Documents/TFG/Albaranes}")
    private String storageLocation;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Mantenemos tu carpeta de uploads genérica si la usas para otras cosas
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:C:/Users/mohag/Documents/TFG/uploads/");

        // Añadimos el manejador específico para los Albaranes
        // Importante: El "/" al final de la ruta es clave
        registry.addResourceHandler("/ver-pdf/**")
                .addResourceLocations("file:" + storageLocation + "/");
    }
}