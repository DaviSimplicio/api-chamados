package dev.davi.chamados;

import jakarta.validation.constraints.NotNull;

public record AlterarStatusRequest(@NotNull Status status) {
}
