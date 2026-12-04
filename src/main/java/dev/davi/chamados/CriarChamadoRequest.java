package dev.davi.chamados;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CriarChamadoRequest(
        @NotBlank @Size(max = 120) String titulo,
        @NotBlank @Size(max = 2000) String descricao,
        @NotNull Prioridade prioridade) {
}
