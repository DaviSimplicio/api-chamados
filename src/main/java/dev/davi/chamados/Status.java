package dev.davi.chamados;

import java.util.Set;

public enum Status {
    ABERTO, EM_ATENDIMENTO, RESOLVIDO, FECHADO;

    public Set<Status> destinosPermitidos() {
        return switch (this) {
            case ABERTO -> Set.of(EM_ATENDIMENTO, FECHADO);
            case EM_ATENDIMENTO -> Set.of(RESOLVIDO, ABERTO);
            case RESOLVIDO -> Set.of(FECHADO, EM_ATENDIMENTO);
            case FECHADO -> Set.of();
        };
    }

    public boolean podeIrPara(Status destino) {
        return destinosPermitidos().contains(destino);
    }
}
