package com.conectaartesa.backend.controller;

import com.conectaartesa.backend.model.Insumo;
import com.conectaartesa.backend.service.InsumoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/insumos")
public class InsumoController {

    private final InsumoService insumoService;

    public InsumoController(InsumoService insumoService) {
        this.insumoService = insumoService;
    }

    // Listar todos os insumos (GET)
    @GetMapping
    public List<Insumo> listarTodos() {
        return insumoService.listarTodos();
    }

    // Cadastrar novo insumo (POST)
    @PostMapping
    public Insumo criarInsumo(@RequestBody Insumo insumo) {
        return insumoService.criar(insumo);
    }

    // Atualizar um insumo existente (PUT)
    @PutMapping("/{id}")
    public Insumo atualizarInsumo(@PathVariable Long id, @RequestBody Insumo insumoDetalhes) {
        return insumoService.atualizar(id, insumoDetalhes);
    }

    // Deletar um insumo (DELETE)
    @DeleteMapping("/{id}")
    public void deletarInsumo(@PathVariable Long id) {
        insumoService.excluir(id);
    }
}
