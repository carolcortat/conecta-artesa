package com.conectaartesa.backend.controller;

import com.conectaartesa.backend.model.Produto;
import com.conectaartesa.backend.service.ProdutoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produtos")
public class ProdutoController {

    private final ProdutoService produtoService;

    public ProdutoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    // Listar todos os produtos (GET)
    @GetMapping
    public List<Produto> listarTodos() {
        return produtoService.listarTodos();
    }

    // Cadastrar novo produto (POST)
    @PostMapping
    public Produto criarProduto(@RequestBody Produto produto) {
        return produtoService.criar(produto);
    }

    // Atualizar produto existente (PUT)
    @PutMapping("/{id}")
    public Produto atualizarProduto(@PathVariable Long id, @RequestBody Produto produtoDetalhes) {
        return produtoService.atualizar(id, produtoDetalhes);
    }

    // Deletar um produto (DELETE) - bloqueia se já foi usado em pedidos
    @DeleteMapping("/{id}")
    public void deletarProduto(@PathVariable Long id) {
        produtoService.excluir(id);
    }
}
