package com.pecacerta.api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pecacerta.api.dto.ClienteRequestDTO;
import com.pecacerta.api.dto.ClienteResponseDTO;
import com.pecacerta.api.exception.ConflitoDadosException;
import com.pecacerta.api.exception.RecursoNaoEncontradoException;
import com.pecacerta.api.exception.RegraNegocioException;
import com.pecacerta.api.modell.Cliente;
import com.pecacerta.api.modell.Usuario;
import com.pecacerta.api.repository.ClienteRepository;

@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final UsuarioService usuarioService;

    public ClienteService(ClienteRepository clienteRepository, UsuarioService usuarioService) {
        this.clienteRepository = clienteRepository;
        this.usuarioService = usuarioService;
    }

    @Transactional(readOnly = true)
    public List<ClienteResponseDTO> listarTodos() {
        return clienteRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponseDTO buscarPorId(Long id) {
        return toResponseDTO(buscarEntidadePorId(id));
    }

    @Transactional
    public ClienteResponseDTO criar(ClienteRequestDTO dto) {
        if (clienteRepository.existsByCpf(dto.cpf())) {
            throw new ConflitoDadosException("Já existe um cliente cadastrado com o CPF: " + dto.cpf());
        }

        Usuario usuario = resolverUsuario(dto.usuarioId(), null);

        Cliente cliente = new Cliente();
        cliente.setNome(dto.nome());
        cliente.setCpf(dto.cpf());
        cliente.setEmail(dto.email());
        cliente.setTelefone(dto.telefone());
        cliente.setEndereco(dto.endereco());
        cliente.setUsuario(usuario);

        return toResponseDTO(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponseDTO atualizar(Long id, ClienteRequestDTO dto) {
        Cliente cliente = buscarEntidadePorId(id);

        if (!cliente.getCpf().equals(dto.cpf()) && clienteRepository.existsByCpf(dto.cpf())) {
            throw new ConflitoDadosException("Já existe outro cliente cadastrado com o CPF: " + dto.cpf());
        }

        Long usuarioAtualId = cliente.getUsuario() != null ? cliente.getUsuario().getId() : null;
        Usuario usuario = resolverUsuario(dto.usuarioId(), usuarioAtualId);

        cliente.setNome(dto.nome());
        cliente.setCpf(dto.cpf());
        cliente.setEmail(dto.email());
        cliente.setTelefone(dto.telefone());
        cliente.setEndereco(dto.endereco());
        cliente.setUsuario(usuario);

        return toResponseDTO(clienteRepository.save(cliente));
    }

    @Transactional
    public void deletar(Long id) {
        Cliente cliente = buscarEntidadePorId(id);

        if (cliente.getPedidos() != null && !cliente.getPedidos().isEmpty()) {
            throw new RegraNegocioException("Não é possível excluir um cliente que possui pedidos registrados.");
        }

        clienteRepository.delete(cliente);
    }

    public Cliente buscarEntidadePorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado com ID: " + id));
    }

    private Usuario resolverUsuario(Long novoUsuarioId, Long usuarioAtualId) {
        if (novoUsuarioId == null) {
            return null;
        }
        if (!novoUsuarioId.equals(usuarioAtualId) && clienteRepository.existsByUsuarioId(novoUsuarioId)) {
            throw new ConflitoDadosException("Este usuário já está vinculado a outro cliente.");
        }
        return usuarioService.buscarEntidadePorId(novoUsuarioId);
    }

    private ClienteResponseDTO toResponseDTO(Cliente cliente) {
        return new ClienteResponseDTO(
                cliente.getId(),
                cliente.getNome(),
                cliente.getCpf(),
                cliente.getEmail(),
                cliente.getTelefone(),
                cliente.getEndereco(),
                cliente.possuiConta(),
                cliente.getUsuario() != null ? cliente.getUsuario().getId() : null
        );
    }
}