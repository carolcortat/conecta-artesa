package com.conectaartesa.backend.service;

import com.conectaartesa.backend.exception.ArmazenamentoException;
import com.conectaartesa.backend.exception.RegraNegocioException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@Service
public class UploadService {

    private static final Map<String, String> EXTENSOES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/gif", ".gif",
            "image/webp", ".webp"
    );

    // Pasta onde as imagens enviadas ficam salvas. Vem da variável UPLOAD_DIR
    // (padrão: "uploads", dentro da pasta de execução do backend).
    private final Path pasta;

    public UploadService(@Value("${app.upload-dir}") String pastaConfigurada) {
        this.pasta = Paths.get(pastaConfigurada).toAbsolutePath().normalize();
    }

    public Path getPasta() {
        return pasta;
    }

    // Valida e salva a imagem. Devolve o nome do arquivo gerado (a URL pública é montada no controller)
    public String salvarImagem(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new RegraNegocioException("Nenhum arquivo enviado.");
        }

        String extensao = EXTENSOES.get(arquivo.getContentType());
        if (extensao == null) {
            throw new RegraNegocioException("Envie uma imagem JPG, PNG, GIF ou WEBP.");
        }

        try (InputStream entrada = arquivo.getInputStream()) {
            Files.createDirectories(pasta);
            // Nome gerado pelo sistema (evita nomes repetidos e caracteres perigosos)
            String nome = UUID.randomUUID() + extensao;
            Files.copy(entrada, pasta.resolve(nome), StandardCopyOption.REPLACE_EXISTING);
            return nome;
        } catch (IOException e) {
            throw new ArmazenamentoException("Não foi possível salvar a imagem.", e);
        }
    }
}
