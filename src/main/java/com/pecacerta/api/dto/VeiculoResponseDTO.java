package com.pecacerta.api.dto;

public record VeiculoResponseDTO(
        Long id,
        String marca,
        String modelo,
        Integer anoInicial,
        Integer anoFinal
) {
}