package dev.davi.chamados;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import org.junit.jupiter.api.Test;

class StatusTest {

    private static final Instant AGORA = Instant.parse("2026-12-04T10:00:00Z");

    @Test
    void abertoVaiParaAtendimentoMasNaoParaResolvido() {
        assertTrue(Status.ABERTO.podeIrPara(Status.EM_ATENDIMENTO));
        assertFalse(Status.ABERTO.podeIrPara(Status.RESOLVIDO));
    }

    @Test
    void fechadoNaoVaiParaLugarNenhum() {
        for (Status destino : Status.values()) {
            assertFalse(Status.FECHADO.podeIrPara(destino));
        }
    }

    @Test
    void resolvidoPodeSerReaberto() {
        assertTrue(Status.RESOLVIDO.podeIrPara(Status.EM_ATENDIMENTO));
    }

    @Test
    void chamadoNasceAbertoComAsDatasIguais() {
        Chamado chamado = new Chamado("Erro no login", "Nao entra", Prioridade.ALTA, AGORA);
        assertEquals(Status.ABERTO, chamado.getStatus());
        assertEquals(chamado.getCriadoEm(), chamado.getAtualizadoEm());
    }

    @Test
    void mudancaValidaAtualizaStatusEData() {
        Chamado chamado = new Chamado("Erro", "Detalhe", Prioridade.BAIXA, AGORA);
        Instant depois = AGORA.plusSeconds(60);
        chamado.mudarStatus(Status.EM_ATENDIMENTO, depois);
        assertEquals(Status.EM_ATENDIMENTO, chamado.getStatus());
        assertEquals(depois, chamado.getAtualizadoEm());
        assertEquals(AGORA, chamado.getCriadoEm());
    }

    @Test
    void mudancaInvalidaLancaExcecaoENaoAlteraNada() {
        Chamado chamado = new Chamado("Erro", "Detalhe", Prioridade.BAIXA, AGORA);
        assertThrows(TransicaoInvalidaException.class,
                () -> chamado.mudarStatus(Status.RESOLVIDO, AGORA.plusSeconds(5)));
        assertEquals(Status.ABERTO, chamado.getStatus());
        assertEquals(AGORA, chamado.getAtualizadoEm());
    }
}
