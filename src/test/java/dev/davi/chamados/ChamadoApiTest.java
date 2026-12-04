package dev.davi.chamados;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class ChamadoApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ChamadoRepository repositorio;

    @BeforeEach
    void limpar() {
        repositorio.deleteAll();
    }

    private String criar(String titulo) throws Exception {
        MvcResult resultado = mvc.perform(post("/chamados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"" + titulo + "\",\"descricao\":\"Detalhe\",\"prioridade\":\"ALTA\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return resultado.getResponse().getHeader("Location");
    }

    @Test
    void criaChamadoComStatusAbertoELocation() throws Exception {
        mvc.perform(post("/chamados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"  Erro no login  \",\"descricao\":\"Nao entra\",\"prioridade\":\"MEDIA\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status", is("ABERTO")))
                .andExpect(jsonPath("$.titulo", is("Erro no login")));
    }

    @Test
    void recusaDadosInvalidosListandoOsCampos() throws Exception {
        mvc.perform(post("/chamados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"\",\"descricao\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.titulo").exists())
                .andExpect(jsonPath("$.campos.prioridade").exists());
    }

    @Test
    void recusaPrioridadeDesconhecida() throws Exception {
        mvc.perform(post("/chamados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\":\"a\",\"descricao\":\"b\",\"prioridade\":\"URGENTISSIMA\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void buscaChamadoInexistenteDa404() throws Exception {
        mvc.perform(get("/chamados/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem", is("Chamado 999 nao encontrado")));
    }

    @Test
    void mudaStatusPeloCaminhoPermitido() throws Exception {
        String local = criar("A");
        mvc.perform(patch(local + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"EM_ATENDIMENTO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("EM_ATENDIMENTO")));
    }

    @Test
    void transicaoProibidaDa409() throws Exception {
        String local = criar("A");
        mvc.perform(patch(local + "/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"RESOLVIDO\"}"))
                .andExpect(status().isConflict());
        mvc.perform(get(local)).andExpect(jsonPath("$.status", is("ABERTO")));
    }

    @Test
    void listaFiltrandoPorStatusEPaginando() throws Exception {
        String primeiro = criar("A");
        criar("B");
        criar("C");
        mvc.perform(patch(primeiro + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"EM_ATENDIMENTO\"}")).andExpect(status().isOk());

        mvc.perform(get("/chamados").param("status", "ABERTO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page.totalElements", is(2)));

        mvc.perform(get("/chamados").param("tamanho", "2"))
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.page.totalPages", is(2)));
    }

    @Test
    void statusDeFiltroInvalidoDa400() throws Exception {
        mvc.perform(get("/chamados").param("status", "NADA"))
                .andExpect(status().isBadRequest());
    }
}
