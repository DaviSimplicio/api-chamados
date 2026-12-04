package dev.davi.chamados;

public class TransicaoInvalidaException extends RuntimeException {

    public TransicaoInvalidaException(Status origem, Status destino) {
        super("Nao e possivel mudar de " + origem + " para " + destino);
    }
}
