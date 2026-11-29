package com.pecacerta.api.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pecacerta.api.dto.ItemPedidoRequestDTO;
import com.pecacerta.api.dto.ItemPedidoResponseDTO;
import com.pecacerta.api.dto.PedidoRequestDTO;
import com.pecacerta.api.dto.PedidoResponseDTO;
import com.pecacerta.api.exception.RecursoNaoEncontradoException;
import com.pecacerta.api.exception.RegraNegocioException;
import com.pecacerta.api.model.enums.StatusPedido;
import com.pecacerta.api.modell.Cliente;
import com.pecacerta.api.modell.ItemPedido;
import com.pecacerta.api.modell.Pedido;
import com.pecacerta.api.modell.Produto;
import com.pecacerta.api.repository.PedidoRepository;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteService clienteService;
    private final ProdutoService produtoService;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ClienteService clienteService,
            ProdutoService produtoService) {
        this.pedidoRepository = pedidoRepository;
        this.clienteService = clienteService;
        this.produtoService = produtoService;
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarTodos() {
        return pedidoRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponseDTO buscarPorId(Long id) {
        return toResponseDTO(buscarEntidadePorId(id));
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarPorCliente(Long clienteId) {
        clienteService.buscarEntidadePorId(clienteId);
        return pedidoRepository.findByClienteId(clienteId)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoResponseDTO> listarPorStatus(StatusPedido status) {
        return pedidoRepository.findByStatus(status)
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Transactional
    public PedidoResponseDTO criar(PedidoRequestDTO dto) {
        Cliente cliente = clienteService.buscarEntidadePorId(dto.clienteId());

        Pedido pedido = new Pedido();
        pedido.setCliente(cliente);
        pedido.setDataPedido(LocalDateTime.now());
        pedido.setStatus(StatusPedido.CRIADO);

        for (ItemPedidoRequestDTO itemDTO : dto.itens()) {
            Produto produto = produtoService.buscarEntidadePorId(itemDTO.produtoId());

            if (!Boolean.TRUE.equals(produto.getAtivo())) {
                throw new RegraNegocioException("O produto '" + produto.getNome() + "' está inativo e não pode ser vendido.");
            }

            if (produto.getQuantidadeEstoque() < itemDTO.quantidade()) {
                throw new RegraNegocioException(
                        "Estoque insuficiente para o produto '" + produto.getNome()
                        + "'. Disponível: " + produto.getQuantidadeEstoque()
                        + ", solicitado: " + itemDTO.quantidade());
            }

            produto.baixarEstoque(itemDTO.quantidade());

            ItemPedido item = new ItemPedido();
            item.setProduto(produto);
            item.setQuantidade(itemDTO.quantidade());
            item.setPrecoUnitario(produto.getPreco());

            pedido.adicionarItem(item);
        }

        pedido.somarItens();
        Pedido salvo = pedidoRepository.save(pedido);
        return toResponseDTO(salvo);
    }

    @Transactional
    public PedidoResponseDTO alterarStatus(Long id, StatusPedido novoStatus) {
        if (novoStatus == null) {
            throw new RegraNegocioException("O novo status do pedido é obrigatório.");
        }

        if (novoStatus == StatusPedido.CANCELADO) {
            return cancelar(id);
        }

        Pedido pedido = buscarEntidadePorId(id);

        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new RegraNegocioException("Não é possível alterar o status de um pedido já cancelado.");
        }

        if (pedido.getStatus() == StatusPedido.ENTREGUE) {
            throw new RegraNegocioException("Este pedido já foi entregue e não pode ter seu status alterado.");
        }

        pedido.alterarStatus(novoStatus);
        return toResponseDTO(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponseDTO cancelar(Long id) {
        Pedido pedido = buscarEntidadePorId(id);

        if (pedido.getStatus() == StatusPedido.CANCELADO) {
            throw new RegraNegocioException("Este pedido já está cancelado.");
        }

        if (pedido.getStatus() == StatusPedido.ENTREGUE) {
            throw new RegraNegocioException("Não é possível cancelar um pedido que já foi entregue.");
        }

        for (ItemPedido item : pedido.getItens()) {
            item.getProduto().reporEstoque(item.getQuantidade());
        }

        pedido.cancelar();
        return toResponseDTO(pedidoRepository.save(pedido));
    }

    public Pedido buscarEntidadePorId(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado com ID: " + id));
    }

    private PedidoResponseDTO toResponseDTO(Pedido pedido) {
        List<ItemPedidoResponseDTO> itensDTO = pedido.getItens()
                .stream()
                .map(item -> new ItemPedidoResponseDTO(
                        item.getId(),
                        item.getProduto().getId(),
                        item.getProduto().getCodigo(),
                        item.getProduto().getNome(),
                        item.getQuantidade(),
                        item.getPrecoUnitario(),
                        item.subtotal()))
                .toList();

        return new PedidoResponseDTO(
                pedido.getId(),
                pedido.getDataPedido(),
                pedido.getStatus(),
                pedido.getValorTotal(),
                pedido.getCliente().getId(),
                pedido.getCliente().getNome(),
                itensDTO
        );
    }
}