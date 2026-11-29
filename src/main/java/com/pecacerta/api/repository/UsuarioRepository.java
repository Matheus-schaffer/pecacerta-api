package com.pecacerta.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pecacerta.api.modell.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmailIgnoreCase(String email);
}