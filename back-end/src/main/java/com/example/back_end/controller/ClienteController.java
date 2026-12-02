package com.example.back_end.controller;

import com.example.back_end.model.domain.Cliente;
import com.example.back_end.model.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/clientes")
@Tag(name = "Clientes", description = "Operações para administrar titulares e dependentes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    @Operation(summary = "Listar clientes", description = "Retorna todos os clientes em ordem de cadastro.")
    @ApiResponse(responseCode = "200", description = "Clientes listados com sucesso")
    public List<Cliente> listarTodos() {
        return clienteService.listarTodos();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar cliente", description = "Busca um cliente pelo identificador informado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cliente encontrado"),
            @ApiResponse(responseCode = "404", description = "Cliente não encontrado")
    })
    public Cliente buscarPorId(
            @Parameter(description = "Identificador do cliente", example = "1") @PathVariable Long id
    ) {
        return clienteService.buscarPorId(id);
    }

    @PostMapping
    @Operation(summary = "Cadastrar cliente", description = "Cria um titular ou um dependente vinculado a um titular.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Cliente cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Titular não encontrado")
    })
    public ResponseEntity<Cliente> cadastrar(@RequestBody Cliente dadosCliente) {
        Cliente cadastrado = clienteService.cadastrar(dadosCliente);
        return ResponseEntity.created(URI.create("/api/clientes/" + cadastrado.getId())).body(cadastrado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar cliente", description = "Altera dados, tipo, titular ou situação do cliente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cliente atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Cliente ou titular não encontrado")
    })
    public Cliente atualizar(
            @Parameter(description = "Identificador do cliente", example = "1") @PathVariable Long id,
            @RequestBody Cliente dadosCliente
    ) {
        return clienteService.atualizar(id, dadosCliente);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Excluir cliente", description = "Remove um cliente sem dependentes nem locações.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Cliente excluído com sucesso"),
            @ApiResponse(responseCode = "400", description = "Cliente possui dependentes ou locações"),
            @ApiResponse(responseCode = "404", description = "Cliente não encontrado")
    })
    public ResponseEntity<Void> excluir(
            @Parameter(description = "Identificador do cliente", example = "1") @PathVariable Long id
    ) {
        clienteService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
