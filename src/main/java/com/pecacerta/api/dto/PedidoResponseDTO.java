package com.pecacerta.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.pecacerta.api.model.enums.StatusPedido;

public record PedidoResponseDTO(
        Long id,
        LocalDateTime dataPedido,
        StatusPedido status,
        BigDecimal valorTotal,
        Long clienteId,
        String clienteNome,
        List<ItemPedidoResponseDTO> itens
) {
}