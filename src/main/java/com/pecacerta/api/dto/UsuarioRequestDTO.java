package com.pecacerta.api.dto;

import com.pecacerta.api.model.enums.Perfil;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UsuarioRequestDTO(
        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "E-mail inválido")
        @Size(max = 120, message = "O e-mail deve ter no máximo 120 caracteres")
        String email,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 4, max = 100, message = "A senha deve ter entre 4 e 100 caracteres")
        String senha,

        @NotNull(message = "O perfil é obrigatório")
        Perfil perfil,

        Boolean ativo
) {
}