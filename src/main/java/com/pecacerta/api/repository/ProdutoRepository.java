package com.pecacerta.api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pecacerta.api.modell.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    boolean existsByCodigoIgnoreCase(String codigo);

    List<Produto> findByCategoriaId(Long categoriaId);

    List<Produto> findByVeiculosId(Long veiculoId);

    List<Produto> findByNomeContainingIgnoreCaseOrCodigoContainingIgnoreCase(String nome, String codigo);
}