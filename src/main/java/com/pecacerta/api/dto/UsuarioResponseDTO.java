package com.pecacerta.api.dto;

import com.pecacerta.api.model.enums.Perfil;

public record UsuarioResponseDTO(
        Long id,
        String email,
        Perfil perfil,
        Boolean ativo
) {
}