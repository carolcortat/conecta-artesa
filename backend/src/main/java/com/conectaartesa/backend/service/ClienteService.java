package com.conectaartesa.backend.service;

import com.conectaartesa.backend.exception.RecursoNaoEncontradoException;
import com.conectaartesa.backend.exception.RegraNegocioException;
import com.conectaartesa.backend.model.Cliente;
import com.conectaartesa.backend.repository.ClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public List<Cliente> listarTodos() {
        return clienteRepository.findAll();
    }

    @Transactional
    public Cliente criar(Cliente cliente) {
        validarNome(cliente);
        cliente.setId(null);
        cliente.setNome(cliente.getNome().trim());
        return clienteRepository.save(cliente);
    }

    @Transactional
    public Cliente atualizar(Long id, Cliente detalhes) {
        validarNome(detalhes);
        Cliente cliente = buscar(id);
        cliente.setNome(detalhes.getNome().trim());
        cliente.setTelefone(detalhes.getTelefone());
        cliente.setEmail(detalhes.getEmail());
        cliente.setEndereco(detalhes.getEndereco());
        return clienteRepository.save(cliente);
    }

    // Os pedidos do cliente continuam guardando o nome dele, então podem ficar
    @Transactional
    public void excluir(Long id) {
        clienteRepository.delete(buscar(id));
    }

    private Cliente buscar(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado (id " + id + ")."));
    }

    private void validarNome(Cliente cliente) {
        if (cliente.getNome() == null || cliente.getNome().trim().isEmpty()) {
            throw new RegraNegocioException("Informe o nome do cliente.");
        }
    }
}
