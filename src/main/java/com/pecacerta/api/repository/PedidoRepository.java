package com.pecacerta.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pecacerta.api.model.enums.StatusPedido;
import com.pecacerta.api.modell.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByClienteId(Long clienteId);

    List<Pedido> findByStatus(StatusPedido status);
}