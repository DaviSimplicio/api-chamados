package dev.davi.chamados;

import java.time.Instant;

public record ChamadoResponse(
        Long id,
        String titulo,
        String descricao,
        Prioridade prioridade,
        Status status,
        Instant criadoEm,
        Instant atualizadoEm) {

    public static ChamadoResponse de(Chamado c) {
        return new ChamadoResponse(c.getId(), c.getTitulo(), c.getDescricao(), c.getPrioridade(),
                c.getStatus(), c.getCriadoEm(), c.getAtualizadoEm());
    }
}
