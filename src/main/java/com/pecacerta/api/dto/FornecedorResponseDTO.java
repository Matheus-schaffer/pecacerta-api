package com.pecacerta.api.dto;

public record FornecedorResponseDTO(
        Long id,
        String razaoSocial,
        String cnpj,
        String email,
        String telefone
) {
}