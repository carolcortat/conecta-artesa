package com.conectaartesa.backend.controller;

import com.conectaartesa.backend.service.UploadService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.Map;

@RestController
@RequestMapping("/api/uploads")
public class UploadController {

    private final UploadService uploadService;

    public UploadController(UploadService uploadService) {
        this.uploadService = uploadService;
    }

    // Recebe uma imagem, salva na pasta e devolve o endereço (URL) para guardar no produto
    @PostMapping
    public Map<String, String> enviar(@RequestParam("arquivo") MultipartFile arquivo) {
        String nome = uploadService.salvarImagem(arquivo);

        // Montar a URL pública é coisa da camada web, por isso fica aqui
        String url = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/uploads/")
                .path(nome)
                .toUriString();
        return Map.of("url", url);
    }
}
