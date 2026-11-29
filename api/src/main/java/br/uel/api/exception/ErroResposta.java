package br.uel.api.exception;

import java.time.LocalDateTime;
import java.util.Map;

// Usado para que o Spring Boot retorne um JSON com os detalhes do erro, incluindo campos inválidos
public record ErroResposta(LocalDateTime timestamp, int status, String erro, String caminho, Map<String, String> campos) {
}
