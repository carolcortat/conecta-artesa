package com.conectaartesa.backend.service;

import com.conectaartesa.backend.exception.ConflitoException;
import com.conectaartesa.backend.exception.RecursoNaoEncontradoException;
import com.conectaartesa.backend.exception.RegraNegocioException;
import com.conectaartesa.backend.model.ItemPedido;
import com.conectaartesa.backend.model.Pedido;
import com.conectaartesa.backend.model.Produto;
import com.conectaartesa.backend.repository.PedidoRepository;
import com.conectaartesa.backend.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final PedidoRepository pedidoRepository;

    public ProdutoService(ProdutoRepository produtoRepository, PedidoRepository pedidoRepository) {
        this.produtoRepository = produtoRepository;
        this.pedidoRepository = pedidoRepository;
    }

    public List<Produto> listarTodos() {
        return produtoRepository.findAll();
    }

    @Transactional
    public Produto criar(Produto produto) {
        produto.setId(null);
        return produtoRepository.save(produto);
    }

    @Transactional
    public Produto atualizar(Long id, Produto detalhes) {
        Produto produto = buscar(id);
        produto.setNome(detalhes.getNome());
        produto.setCategoria(detalhes.getCategoria());
        produto.setDescricao(detalhes.getDescricao());
        produto.setCustoInsumos(detalhes.getCustoInsumos());
        produto.setPrecoFinal(detalhes.getPrecoFinal());
        produto.setQuantidadeEstoque(detalhes.getQuantidadeEstoque());
        produto.setImagemUrl(detalhes.getImagemUrl());
        return produtoRepository.save(produto);
    }

    // Bloqueia a exclusão se o produto já foi usado em algum pedido
    @Transactional
    public void excluir(Long id) {
        Produto produto = buscar(id);
        if (usadoEmPedidos(id)) {
            throw new ConflitoException(
                    "Este produto já está em pedidos e não pode ser excluído. Exclua os pedidos antes.");
        }
        produtoRepository.delete(produto);
    }

    // Aplica variações no estoque (delta negativo baixa, positivo devolve).
    // Primeiro confere tudo; só altera se estiver tudo certo. Se algo estiver errado,
    // lança RegraNegocioException sem ter alterado nenhum produto.
    @Transactional
    public void ajustarEstoque(Map<Long, Integer> variacao) {
        List<Produto> produtosAlterados = new ArrayList<>();
        List<Integer> novasQuantidades = new ArrayList<>();

        for (Map.Entry<Long, Integer> entrada : variacao.entrySet()) {
            int delta = entrada.getValue();
            if (delta == 0) {
                continue;
            }
            Produto produto = produtoRepository.findById(entrada.getKey()).orElse(null);
            if (produto == null) {
                if (delta < 0) {
                    throw new RegraNegocioException("Produto não encontrado (id " + entrada.getKey() + ").");
                }
                continue; // devolução para um produto que não existe mais: ignora
            }
            int atual = produto.getQuantidadeEstoque() == null ? 0 : produto.getQuantidadeEstoque();
            int novo = atual + delta;
            if (novo < 0) {
                throw new RegraNegocioException("Estoque insuficiente de \"" + produto.getNome()
                        + "\": disponível " + atual + ", necessário " + (-delta) + ".");
            }
            produtosAlterados.add(produto);
            novasQuantidades.add(novo);
        }

        for (int i = 0; i < produtosAlterados.size(); i++) {
            produtosAlterados.get(i).setQuantidadeEstoque(novasQuantidades.get(i));
        }
        produtoRepository.saveAll(produtosAlterados);
    }

    private Produto buscar(Long id) {
        return produtoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Produto não encontrado (id " + id + ")."));
    }

    // Verifica se o produto aparece em algum pedido (itens novos ou pedidos antigos)
    private boolean usadoEmPedidos(Long produtoId) {
        for (Pedido pedido : pedidoRepository.findAll()) {
            if (produtoId.equals(pedido.getProdutoId())) {
                return true;
            }
            if (pedido.getItens() != null) {
                for (ItemPedido item : pedido.getItens()) {
                    if (produtoId.equals(item.getProdutoId())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
