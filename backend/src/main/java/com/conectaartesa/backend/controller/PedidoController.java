package com.conectaartesa.backend.controller;

import com.conectaartesa.backend.model.Pedido;
import com.conectaartesa.backend.service.PedidoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    // Listar todos os pedidos (GET)
    @GetMapping
    public List<Pedido> listarTodos() {
        return pedidoService.listarTodos();
    }

    // Cadastrar novo pedido (POST)
    @PostMapping
    public Pedido criarPedido(@RequestBody Pedido pedido) {
        return pedidoService.criar(pedido);
    }

    // Atualizar pedido existente (PUT)
    @PutMapping("/{id}")
    public Pedido atualizarPedido(@PathVariable Long id, @RequestBody Pedido detalhes) {
        return pedidoService.atualizar(id, detalhes);
    }

    // Deletar um pedido (DELETE) - devolve o estoque se ele já tinha sido baixado
    @DeleteMapping("/{id}")
    public void deletarPedido(@PathVariable Long id) {
        pedidoService.excluir(id);
    }
}
