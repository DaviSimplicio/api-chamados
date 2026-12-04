package dev.davi.chamados;

import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    private static final int TAMANHO_MAXIMO = 50;

    private final ChamadoService servico;

    public ChamadoController(ChamadoService servico) {
        this.servico = servico;
    }

    @PostMapping
    public ResponseEntity<ChamadoResponse> criar(@Valid @RequestBody CriarChamadoRequest pedido) {
        Chamado chamado = servico.criar(pedido);
        return ResponseEntity.created(URI.create("/chamados/" + chamado.getId())).body(ChamadoResponse.de(chamado));
    }

    @GetMapping("/{id}")
    public ChamadoResponse buscar(@PathVariable Long id) {
        return ChamadoResponse.de(servico.buscar(id));
    }

    @GetMapping
    public Page<ChamadoResponse> listar(
            @RequestParam(required = false) Status status,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanho) {
        int tamanhoSeguro = Math.min(Math.max(tamanho, 1), TAMANHO_MAXIMO);
        PageRequest paginacao = PageRequest.of(Math.max(pagina, 0), tamanhoSeguro, Sort.by("id"));
        return servico.listar(status, paginacao).map(ChamadoResponse::de);
    }

    @PatchMapping("/{id}/status")
    public ChamadoResponse mudarStatus(@PathVariable Long id, @Valid @RequestBody AlterarStatusRequest pedido) {
        return ChamadoResponse.de(servico.mudarStatus(id, pedido.status()));
    }
}
