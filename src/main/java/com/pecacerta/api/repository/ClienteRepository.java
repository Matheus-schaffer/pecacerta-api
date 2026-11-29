package com.pecacerta.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pecacerta.api.modell.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByCpf(String cpf);

    boolean existsByUsuarioId(Long usuarioId);
}