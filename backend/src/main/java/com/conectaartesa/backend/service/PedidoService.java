package com.conectaartesa.backend.service;

import com.conectaartesa.backend.exception.RecursoNaoEncontradoException;
import com.conectaartesa.backend.exception.RegraNegocioException;
import com.conectaartesa.backend.model.ItemPedido;
import com.conectaartesa.backend.model.Pedido;
import com.conectaartesa.backend.repository.PedidoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Regra de estoque: o estoque dos produtos é baixado quando o pedido fica "Entregue"
// e devolvido se o pedido sair desse status, for editado ou excluído.
@Service
public class PedidoService {

    private static final String STATUS_ENTREGUE = "Entregue";

    private final PedidoRepository pedidoRepository;
    private final ProdutoService produtoService;

    public PedidoService(PedidoRepository pedidoRepository, ProdutoService produtoService) {
        this.pedidoRepository = pedidoRepository;
        this.produtoService = produtoService;
    }

    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    @Transactional
    public Pedido criar(Pedido pedido) {
        pedido.setId(null);
        prepararItens(pedido);

        boolean entregue = STATUS_ENTREGUE.equals(pedido.getStatusPedido());
        if (entregue) {
            produtoService.ajustarEstoque(agrupar(pedido.getItens(), -1));
        }
        pedido.setEstoqueBaixado(entregue);

        return pedidoRepository.save(pedido);
    }

    @Transactional
    public Pedido atualizar(Long id, Pedido detalhes) {
        Pedido pedido = buscar(id);
        prepararItens(detalhes);

        // Variação líquida do estoque: devolve o que foi baixado antes e baixa o novo, se for o caso
        Map<Long, Integer> variacao = new HashMap<>();
        if (Boolean.TRUE.equals(pedido.getEstoqueBaixado())) {
            somarMapas(variacao, agrupar(pedido.getItens(), 1));
        }
        boolean deveBaixar = STATUS_ENTREGUE.equals(detalhes.getStatusPedido());
        if (deveBaixar) {
            somarMapas(variacao, agrupar(detalhes.getItens(), -1));
        }
        produtoService.ajustarEstoque(variacao);

        pedido.setClienteNome(detalhes.getClienteNome());
        pedido.setClienteId(detalhes.getClienteId());
        pedido.getItens().clear();
        pedido.getItens().addAll(new ArrayList<>(detalhes.getItens()));
        pedido.setProdutoId(detalhes.getProdutoId());
        pedido.setQuantidade(detalhes.getQuantidade());
        pedido.setValorUnitario(detalhes.getValorUnitario());
        pedido.setValorTotal(detalhes.getValorTotal());
        pedido.setDataEntrega(detalhes.getDataEntrega());
        pedido.setStatusPedido(detalhes.getStatusPedido());
        pedido.setPagamentoRecebido(detalhes.getPagamentoRecebido());
        pedido.setFormaPagamento(detalhes.getFormaPagamento());
        pedido.setObservacoes(detalhes.getObservacoes());
        pedido.setEstoqueBaixado(deveBaixar);

        return pedidoRepository.save(pedido);
    }

    // Devolve o estoque se ele já tinha sido baixado
    @Transactional
    public void excluir(Long id) {
        Pedido pedido = buscar(id);
        if (Boolean.TRUE.equals(pedido.getEstoqueBaixado())) {
            produtoService.ajustarEstoque(agrupar(pedido.getItens(), 1));
        }
        pedidoRepository.delete(pedido);
    }

    private Pedido buscar(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado (id " + id + ")."));
    }

    // Valida os itens e recalcula quantidade e total no servidor
    private void prepararItens(Pedido pedido) {
        List<ItemPedido> itens = pedido.getItens();
        if (itens == null || itens.isEmpty()) {
            throw new RegraNegocioException("Adicione pelo menos um produto ao pedido.");
        }

        int quantidadeTotal = 0;
        double total = 0;
        for (ItemPedido item : itens) {
            if (item.getProdutoId() == null || item.getQuantidade() == null || item.getQuantidade() < 1) {
                throw new RegraNegocioException(
                        "Todos os produtos do pedido precisam ter produto e quantidade válidos.");
            }
            double valor = item.getValorUnitario() == null ? 0 : item.getValorUnitario();
            quantidadeTotal += item.getQuantidade();
            total += valor * item.getQuantidade();
        }

        ItemPedido primeiro = itens.get(0);
        pedido.setProdutoId(primeiro.getProdutoId());
        pedido.setValorUnitario(primeiro.getValorUnitario());
        pedido.setQuantidade(quantidadeTotal);
        pedido.setValorTotal(Math.round(total * 100.0) / 100.0);
    }

    // Soma as quantidades por produto, multiplicadas pelo sinal (-1 baixa, +1 devolve)
    private Map<Long, Integer> agrupar(List<ItemPedido> itens, int sinal) {
        Map<Long, Integer> mapa = new HashMap<>();
        if (itens == null) {
            return mapa;
        }
        for (ItemPedido item : itens) {
            if (item.getProdutoId() == null || item.getQuantidade() == null) {
                continue;
            }
            mapa.merge(item.getProdutoId(), sinal * item.getQuantidade(), Integer::sum);
        }
        return mapa;
    }

    private void somarMapas(Map<Long, Integer> destino, Map<Long, Integer> origem) {
        for (Map.Entry<Long, Integer> entrada : origem.entrySet()) {
            destino.merge(entrada.getKey(), entrada.getValue(), Integer::sum);
        }
    }
}
