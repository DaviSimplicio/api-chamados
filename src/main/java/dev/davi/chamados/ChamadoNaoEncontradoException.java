package dev.davi.chamados;

public class ChamadoNaoEncontradoException extends RuntimeException {

    public ChamadoNaoEncontradoException(Long id) {
        super("Chamado " + id + " nao encontrado");
    }
}
