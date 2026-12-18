package com.conectaartesa.backend.config;

import com.conectaartesa.backend.service.UploadService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final UploadService uploadService;
    private final String[] origensPermitidas;

    public WebConfig(UploadService uploadService,
                     @Value("${app.cors.allowed-origins}") String[] origensPermitidas) {
        this.uploadService = uploadService;
        this.origensPermitidas = origensPermitidas;
    }

    // CORS em um só lugar: quais endereços do frontend podem chamar a API.
    // Configurado pela variável de ambiente CORS_ALLOWED_ORIGINS.
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(origensPermitidas)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS");
    }

    // Faz as imagens enviadas ficarem acessíveis em http://localhost:8080/uploads/<arquivo>
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path pasta = uploadService.getPasta();
        try {
            Files.createDirectories(pasta);
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível criar a pasta de uploads", e);
        }

        String local = pasta.toUri().toString();
        if (!local.endsWith("/")) {
            local = local + "/";
        }
        registry.addResourceHandler("/uploads/**").addResourceLocations(local);
    }
}
