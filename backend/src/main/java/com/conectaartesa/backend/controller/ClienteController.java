package com.conectaartesa.backend.controller;

import com.conectaartesa.backend.model.Cliente;
import com.conectaartesa.backend.service.ClienteService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    // Listar todos os clientes (GET)
    @GetMapping
    public List<Cliente> listarTodos() {
        return clienteService.listarTodos();
    }

    // Cadastrar novo cliente (POST)
    @PostMapping
    public Cliente criarCliente(@RequestBody Cliente cliente) {
        return clienteService.criar(cliente);
    }

    // Atualizar cliente existente (PUT)
    @PutMapping("/{id}")
    public Cliente atualizarCliente(@PathVariable Long id, @RequestBody Cliente detalhes) {
        return clienteService.atualizar(id, detalhes);
    }

    // Deletar um cliente (DELETE)
    @DeleteMapping("/{id}")
    public void deletarCliente(@PathVariable Long id) {
        clienteService.excluir(id);
    }
}
