package dev.davi.chamados;

import java.time.Clock;
import java.time.Instant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChamadoService {

    private final ChamadoRepository repositorio;
    private final Clock relogio;

    public ChamadoService(ChamadoRepository repositorio, Clock relogio) {
        this.repositorio = repositorio;
        this.relogio = relogio;
    }

    @Transactional
    public Chamado criar(CriarChamadoRequest pedido) {
        Chamado chamado = new Chamado(pedido.titulo().trim(), pedido.descricao().trim(),
                pedido.prioridade(), Instant.now(relogio));
        return repositorio.save(chamado);
    }

    @Transactional(readOnly = true)
    public Chamado buscar(Long id) {
        return repositorio.findById(id).orElseThrow(() -> new ChamadoNaoEncontradoException(id));
    }

    @Transactional(readOnly = true)
    public Page<Chamado> listar(Status status, Pageable paginacao) {
        return status == null ? repositorio.findAll(paginacao) : repositorio.findByStatus(status, paginacao);
    }

    @Transactional
    public Chamado mudarStatus(Long id, Status destino) {
        Chamado chamado = buscar(id);
        chamado.mudarStatus(destino, Instant.now(relogio));
        return chamado;
    }
}
