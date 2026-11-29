package com.pecacerta.api.exception;

import java.time.LocalDateTime;
import java.util.Map;

public record ErroResponse(
        LocalDateTime dataHora,
        Integer status,
        String mensagem,
        String caminho,
        Map<String, String> errosValidacao
) {
    public ErroResponse(LocalDateTime dataHora, Integer status, String mensagem, String caminho) {
        this(dataHora, status, mensagem, caminho, null);
    }
}