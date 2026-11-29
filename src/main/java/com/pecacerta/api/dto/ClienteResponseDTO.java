package com.pecacerta.api.dto;

public record ClienteResponseDTO(
        Long id,
        String nome,
        String cpf,
        String email,
        String telefone,
        String endereco,
        boolean possuiConta,
        Long usuarioId
) {
}