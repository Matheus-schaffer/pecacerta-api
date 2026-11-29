package com.pecacerta.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record VeiculoRequestDTO(
        @NotBlank(message = "A marca é obrigatória")
        @Size(max = 60, message = "A marca deve ter no máximo 60 caracteres")
        String marca,

        @NotBlank(message = "O modelo é obrigatório")
        @Size(max = 80, message = "O modelo deve ter no máximo 80 caracteres")
        String modelo,

        @NotNull(message = "O ano inicial é obrigatório")
        @Min(value = 1900, message = "O ano inicial deve ser maior ou igual a 1900")
        Integer anoInicial,

        @NotNull(message = "O ano final é obrigatório")
        @Min(value = 1900, message = "O ano final deve ser maior ou igual a 1900")
        Integer anoFinal
) {
}