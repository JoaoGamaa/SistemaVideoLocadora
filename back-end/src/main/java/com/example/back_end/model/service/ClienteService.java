package com.example.back_end.model.service;

import com.example.back_end.model.domain.Cliente;
import com.example.back_end.model.repository.ClienteRepository;
import com.example.back_end.model.repository.LocacaoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Set;

@Service
@Transactional
public class ClienteService {

    private static final int TAMANHO_MAXIMO_NOME = 120;
    private static final int TAMANHO_MAXIMO_TELEFONE = 20;
    private static final Set<String> TIPOS_VALIDOS = Set.of("TITULAR", "DEPENDENTE");

    private final ClienteRepository clienteRepository;
    private final LocacaoRepository locacaoRepository;

    public ClienteService(ClienteRepository clienteRepository, LocacaoRepository locacaoRepository) {
        this.clienteRepository = clienteRepository;
        this.locacaoRepository = locacaoRepository;
    }

    public Cliente cadastrar(Cliente dadosCliente) {
        DadosValidados dados = validar(dadosCliente, null);
        return clienteRepository.save(new Cliente(
                dados.nome(), dados.telefone(), dados.tipo(), dados.titular(), dados.ativo()
        ));
    }

    @Transactional(readOnly = true)
    public List<Cliente> listarTodos() {
        return clienteRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @Transactional(readOnly = true)
    public Cliente buscarPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Cliente não encontrado"));
    }

    public Cliente atualizar(Long id, Cliente dadosCliente) {
        Cliente existente = buscarPorId(id);
        DadosValidados dados = validar(dadosCliente, id);

        if ("DEPENDENTE".equals(dados.tipo()) && clienteRepository.existsByTitularId(id)) {
            throw new IllegalArgumentException(
                    "O cliente possui dependentes e não pode se tornar dependente"
            );
        }

        existente.setNome(dados.nome());
        existente.setTelefone(dados.telefone());
        existente.setTipo(dados.tipo());
        existente.setTitular(dados.titular());
        existente.setAtivo(dados.ativo());
        return clienteRepository.save(existente);
    }

    public void excluir(Long id) {
        Cliente existente = buscarPorId(id);
        if (clienteRepository.existsByTitularId(id)) {
            throw new IllegalArgumentException("Não é possível excluir um titular que possui dependentes");
        }
        if (locacaoRepository.existsByClienteId(id)) {
            throw new IllegalArgumentException("Não é possível excluir um cliente com locações registradas");
        }
        clienteRepository.delete(existente);
    }

    private DadosValidados validar(Cliente dadosCliente, Long idAtual) {
        if (dadosCliente == null) {
            throw new IllegalArgumentException("O cliente deve ser informado");
        }

        String nome = dadosCliente.getNome();
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do cliente deve ser informado");
        }
        nome = nome.trim();
        if (nome.length() > TAMANHO_MAXIMO_NOME) {
            throw new IllegalArgumentException("O nome do cliente deve ter no máximo 120 caracteres");
        }

        String telefone = dadosCliente.getTelefone();
        telefone = telefone == null || telefone.isBlank() ? null : telefone.trim();
        if (telefone != null && telefone.length() > TAMANHO_MAXIMO_TELEFONE) {
            throw new IllegalArgumentException("O telefone deve ter no máximo 20 caracteres");
        }

        String tipo = dadosCliente.getTipo();
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("O tipo do cliente deve ser informado");
        }
        tipo = tipo.trim().toUpperCase(Locale.ROOT);
        if (!TIPOS_VALIDOS.contains(tipo)) {
            throw new IllegalArgumentException("O tipo do cliente deve ser TITULAR ou DEPENDENTE");
        }

        Cliente titular = null;
        if ("DEPENDENTE".equals(tipo)) {
            if (dadosCliente.getTitular() == null || dadosCliente.getTitular().getId() == null) {
                throw new IllegalArgumentException("O titular do dependente deve ser informado");
            }
            Long idTitular = dadosCliente.getTitular().getId();
            if (idTitular.equals(idAtual)) {
                throw new IllegalArgumentException("O cliente não pode ser titular de si mesmo");
            }
            titular = clienteRepository.findById(idTitular)
                    .orElseThrow(() -> new NoSuchElementException("Titular não encontrado"));
            if (!"TITULAR".equals(titular.getTipo())) {
                throw new IllegalArgumentException("O titular informado deve ser um cliente do tipo TITULAR");
            }
        }

        return new DadosValidados(nome, telefone, tipo, titular, dadosCliente.isAtivo());
    }

    private record DadosValidados(
            String nome,
            String telefone,
            String tipo,
            Cliente titular,
            boolean ativo
    ) {
    }
}
