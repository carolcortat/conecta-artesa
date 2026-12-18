package com.conectaartesa.backend.service;

import com.conectaartesa.backend.exception.ConflitoException;
import com.conectaartesa.backend.exception.RecursoNaoEncontradoException;
import com.conectaartesa.backend.exception.RegraNegocioException;
import com.conectaartesa.backend.model.Categoria;
import com.conectaartesa.backend.repository.CategoriaRepository;
import com.conectaartesa.backend.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProdutoRepository produtoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, ProdutoRepository produtoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.produtoRepository = produtoRepository;
    }

    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll();
    }

    @Transactional
    public Categoria criar(Categoria categoria) {
        String nome = categoria.getNome() == null ? "" : categoria.getNome().trim();
        if (nome.isEmpty()) {
            throw new RegraNegocioException("Informe o nome da categoria.");
        }
        if (categoriaRepository.existsByNomeIgnoreCase(nome)) {
            throw new ConflitoException("Essa categoria já existe.");
        }
        categoria.setId(null);
        categoria.setNome(nome);
        return categoriaRepository.save(categoria);
    }

    // Bloqueia a exclusão se houver produtos usando a categoria
    @Transactional
    public void excluir(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada (id " + id + ")."));
        if (produtoRepository.existsByCategoria(categoria.getNome())) {
            throw new ConflitoException("Existem produtos nessa categoria.");
        }
        categoriaRepository.delete(categoria);
    }
}
