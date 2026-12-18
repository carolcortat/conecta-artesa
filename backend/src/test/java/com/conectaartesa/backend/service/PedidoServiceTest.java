package com.conectaartesa.backend.service;

import com.conectaartesa.backend.exception.RecursoNaoEncontradoException;
import com.conectaartesa.backend.exception.RegraNegocioException;
import com.conectaartesa.backend.model.ItemPedido;
import com.conectaartesa.backend.model.Pedido;
import com.conectaartesa.backend.model.Produto;
import com.conectaartesa.backend.repository.PedidoRepository;
import com.conectaartesa.backend.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Testa a regra de estoque e o cálculo do total sem subir Spring nem banco de dados
class PedidoServiceTest {

    private PedidoRepository pedidoRepository;
    private ProdutoRepository produtoRepository;
    private PedidoService pedidoService;

    private Produto vela;

    @BeforeEach
    void preparar() {
        pedidoRepository = mock(PedidoRepository.class);
        produtoRepository = mock(ProdutoRepository.class);
        ProdutoService produtoService = new ProdutoService(produtoRepository, pedidoRepository);
        pedidoService = new PedidoService(pedidoRepository, produtoService);

        vela = new Produto("Vela", "Decoração", 5.0, 20.0, 10, null, null);
        vela.setId(1L);
        when(produtoRepository.findById(1L)).thenReturn(Optional.of(vela));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));
    }

    private Pedido pedido(String status, int quantidade, double valorUnitario) {
        ItemPedido item = new ItemPedido();
        item.setProdutoId(1L);
        item.setQuantidade(quantidade);
        item.setValorUnitario(valorUnitario);

        Pedido p = new Pedido();
        p.setClienteNome("Maria");
        p.setStatusPedido(status);
        p.setItens(new ArrayList<>(List.of(item)));
        return p;
    }

    @Test
    void criarPedidoCalculaTotalEQuantidadeNoServidor() {
        Pedido salvo = pedidoService.criar(pedido("Novo", 3, 19.99));

        assertThat(salvo.getQuantidade()).isEqualTo(3);
        assertThat(salvo.getValorTotal()).isEqualTo(59.97);
        assertThat(salvo.getEstoqueBaixado()).isFalse();
        assertThat(vela.getQuantidadeEstoque()).isEqualTo(10); // não entregue: estoque intacto
    }

    @Test
    void criarPedidoEntregueBaixaOEstoque() {
        Pedido salvo = pedidoService.criar(pedido("Entregue", 4, 20.0));

        assertThat(salvo.getEstoqueBaixado()).isTrue();
        assertThat(vela.getQuantidadeEstoque()).isEqualTo(6);
    }

    @Test
    void criarPedidoSemItensEhRecusado() {
        Pedido vazio = pedido("Novo", 1, 10.0);
        vazio.setItens(new ArrayList<>());

        assertThatThrownBy(() -> pedidoService.criar(vazio))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Adicione pelo menos um produto ao pedido.");
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void estoqueInsuficienteImpedeOPedidoEMantemOEstoque() {
        assertThatThrownBy(() -> pedidoService.criar(pedido("Entregue", 11, 20.0)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Estoque insuficiente de \"Vela\"");

        assertThat(vela.getQuantidadeEstoque()).isEqualTo(10);
        verify(pedidoRepository, never()).save(any());
    }

    @Test
    void sairDeEntregueDevolveOEstoque() {
        Pedido existente = pedido("Entregue", 4, 20.0);
        existente.setId(7L);
        existente.setEstoqueBaixado(true);
        vela.setQuantidadeEstoque(6);
        when(pedidoRepository.findById(7L)).thenReturn(Optional.of(existente));

        Pedido salvo = pedidoService.atualizar(7L, pedido("Pronto", 4, 20.0));

        assertThat(salvo.getEstoqueBaixado()).isFalse();
        assertThat(vela.getQuantidadeEstoque()).isEqualTo(10);
    }

    @Test
    void editarPedidoEntregueAplicaApenasADiferencaNoEstoque() {
        Pedido existente = pedido("Entregue", 4, 20.0);
        existente.setId(7L);
        existente.setEstoqueBaixado(true);
        vela.setQuantidadeEstoque(6);
        when(pedidoRepository.findById(7L)).thenReturn(Optional.of(existente));

        pedidoService.atualizar(7L, pedido("Entregue", 5, 20.0));

        assertThat(vela.getQuantidadeEstoque()).isEqualTo(5); // 6 + 4 devolvidos - 5 novos
    }

    @Test
    void excluirPedidoEntregueDevolveOEstoque() {
        Pedido existente = pedido("Entregue", 4, 20.0);
        existente.setId(7L);
        existente.setEstoqueBaixado(true);
        vela.setQuantidadeEstoque(6);
        when(pedidoRepository.findById(7L)).thenReturn(Optional.of(existente));

        pedidoService.excluir(7L);

        assertThat(vela.getQuantidadeEstoque()).isEqualTo(10);
        verify(pedidoRepository).delete(existente);
    }

    @Test
    void excluirPedidoInexistenteLancaNaoEncontrado() {
        when(pedidoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> pedidoService.excluir(99L))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
