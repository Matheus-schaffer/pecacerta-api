package com.pecacerta.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pecacerta.api.modell.Fornecedor;

public interface FornecedorRepository extends JpaRepository<Fornecedor, Long> {

    boolean existsByCnpj(String cnpj);
}