package com.pecacerta.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pecacerta.api.modell.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

    boolean existsByNomeIgnoreCase(String nome);
}