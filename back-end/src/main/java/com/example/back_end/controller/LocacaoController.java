package com.example.back_end.controller;

import com.example.back_end.model.domain.Locacao;
import com.example.back_end.model.service.LocacaoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/locacoes")
@Tag(name = "Locações", description = "Operações de locação e devolução de itens")
public class LocacaoController {

    private final LocacaoService locacaoService;

    public LocacaoController(LocacaoService locacaoService) {
        this.locacaoService = locacaoService;
    }

    @GetMapping
    @Operation(summary = "Listar locações", description = "Retorna as locações da mais recente para a mais antiga.")
    @ApiResponse(responseCode = "200", description = "Locações listadas com sucesso")
    public List<Locacao> listarTodas() {
        return locacaoService.listarTodas();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar locação", description = "Busca uma locação pelo identificador informado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Locação encontrada"),
            @ApiResponse(responseCode = "404", description = "Locação não encontrada")
    })
    public Locacao buscarPorId(
            @Parameter(description = "Identificador da locação", example = "1") @PathVariable Long id
    ) {
        return locacaoService.buscarPorId(id);
    }

    @PostMapping
    @Operation(
            summary = "Locar item",
            description = "Registra a locação de um item disponível para um cliente ativo e o marca como indisponível."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Locação registrada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Cliente inativo ou em atraso, ou item indisponível"),
            @ApiResponse(responseCode = "404", description = "Cliente ou item não encontrado")
    })
    public ResponseEntity<Locacao> locar(@RequestBody Locacao dadosLocacao) {
        Locacao locacao = locacaoService.locar(dadosLocacao);
        return ResponseEntity.created(URI.create("/api/locacoes/" + locacao.getId())).body(locacao);
    }

    @PutMapping("/{id}/devolucao")
    @Operation(
            summary = "Devolver item",
            description = "Registra a devolução, calcula a multa por atraso e libera o item para nova locação."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Devolução registrada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Locação já devolvida"),
            @ApiResponse(responseCode = "404", description = "Locação não encontrada")
    })
    public Locacao devolver(
            @Parameter(description = "Identificador da locação", example = "1") @PathVariable Long id
    ) {
        return locacaoService.devolver(id);
    }
}
