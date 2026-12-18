package com.conectaartesa.backend.controller;

import com.conectaartesa.backend.model.Categoria;
import com.conectaartesa.backend.service.CategoriaService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    // Listar todas as categorias (GET)
    @GetMapping
    public List<Categoria> listarTodas() {
        return categoriaService.listarTodas();
    }

    // Cadastrar nova categoria (POST)
    @PostMapping
    public Categoria criarCategoria(@RequestBody Categoria categoria) {
        return categoriaService.criar(categoria);
    }

    // Excluir categoria (DELETE) - bloqueia se houver produtos nela
    @DeleteMapping("/{id}")
    public void deletarCategoria(@PathVariable Long id) {
        categoriaService.excluir(id);
    }
}
