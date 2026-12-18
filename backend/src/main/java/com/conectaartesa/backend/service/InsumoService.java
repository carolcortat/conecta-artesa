package com.conectaartesa.backend.service;

import com.conectaartesa.backend.exception.RecursoNaoEncontradoException;
import com.conectaartesa.backend.model.Insumo;
import com.conectaartesa.backend.repository.InsumoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InsumoService {

    private final InsumoRepository insumoRepository;

    public InsumoService(InsumoRepository insumoRepository) {
        this.insumoRepository = insumoRepository;
    }

    public List<Insumo> listarTodos() {
        return insumoRepository.findAll();
    }

    @Transactional
    public Insumo criar(Insumo insumo) {
        return insumoRepository.save(insumo);
    }

    @Transactional
    public Insumo atualizar(Long id, Insumo detalhes) {
        Insumo insumo = buscar(id);
        insumo.setNome(detalhes.getNome());
        insumo.setUnidadeMedida(detalhes.getUnidadeMedida());
        insumo.setQuantidadeEstoque(detalhes.getQuantidadeEstoque());
        insumo.setCustoUnitario(detalhes.getCustoUnitario());
        insumo.setEstoqueMinimo(detalhes.getEstoqueMinimo());
        return insumoRepository.save(insumo);
    }

    @Transactional
    public void excluir(Long id) {
        insumoRepository.delete(buscar(id));
    }

    private Insumo buscar(Long id) {
        return insumoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Insumo não encontrado (id " + id + ")."));
    }
}
