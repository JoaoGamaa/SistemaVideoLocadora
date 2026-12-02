package com.example.back_end.model.service;

import com.example.back_end.model.domain.Cliente;
import com.example.back_end.model.domain.Item;
import com.example.back_end.model.domain.Locacao;
import com.example.back_end.model.repository.ClienteRepository;
import com.example.back_end.model.repository.ItemRepository;
import com.example.back_end.model.repository.LocacaoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Regras de locação e devolução.
 * Prazo padrão: 3 dias. Valor = diária da classe x prazo.
 * Multa por atraso = diária da classe x dias de atraso.
 */
@Service
@Transactional
public class LocacaoService {

    static final int PRAZO_DIAS = 3;

    private final LocacaoRepository locacaoRepository;
    private final ClienteRepository clienteRepository;
    private final ItemRepository itemRepository;

    public LocacaoService(
            LocacaoRepository locacaoRepository,
            ClienteRepository clienteRepository,
            ItemRepository itemRepository
    ) {
        this.locacaoRepository = locacaoRepository;
        this.clienteRepository = clienteRepository;
        this.itemRepository = itemRepository;
    }

    public Locacao locar(Locacao dadosLocacao) {
        return locar(dadosLocacao, LocalDate.now());
    }

    Locacao locar(Locacao dadosLocacao, LocalDate hoje) {
        if (dadosLocacao == null) {
            throw new IllegalArgumentException("A locação deve ser informada");
        }
        if (dadosLocacao.getCliente() == null || dadosLocacao.getCliente().getId() == null) {
            throw new IllegalArgumentException("O cliente deve ser informado");
        }
        if (dadosLocacao.getItem() == null || dadosLocacao.getItem().getId() == null) {
            throw new IllegalArgumentException("O item deve ser informado");
        }

        Cliente cliente = clienteRepository.findById(dadosLocacao.getCliente().getId())
                .orElseThrow(() -> new NoSuchElementException("Cliente não encontrado"));
        Item item = itemRepository.findById(dadosLocacao.getItem().getId())
                .orElseThrow(() -> new NoSuchElementException("Item não encontrado"));

        validarClienteHabilitado(cliente);
        if (!item.isDisponivel()) {
            throw new IllegalArgumentException("O item não está disponível para locação");
        }
        if (locacaoRepository.existsByClienteIdAndDataDevolucaoIsNullAndDataDevolucaoPrevistaBefore(
                cliente.getId(), hoje)) {
            throw new IllegalArgumentException("O cliente possui devoluções em atraso");
        }

        BigDecimal diaria = item.getTitulo().getClasse().getValorDiaria();
        BigDecimal valor = diaria.multiply(BigDecimal.valueOf(PRAZO_DIAS));

        item.setDisponivel(false);
        itemRepository.save(item);

        return locacaoRepository.save(new Locacao(
                cliente, item, hoje, hoje.plusDays(PRAZO_DIAS), valor
        ));
    }

    public Locacao devolver(Long id) {
        return devolver(id, LocalDate.now());
    }

    Locacao devolver(Long id, LocalDate dataDevolucao) {
        Locacao locacao = buscarPorId(id);
        if (locacao.getDataDevolucao() != null) {
            throw new IllegalArgumentException("Esta locação já foi devolvida");
        }
        if (dataDevolucao.isBefore(locacao.getDataLocacao())) {
            throw new IllegalArgumentException("A devolução não pode ser anterior à locação");
        }

        long diasAtraso = Math.max(0, ChronoUnit.DAYS.between(locacao.getDataDevolucaoPrevista(), dataDevolucao));
        BigDecimal diaria = locacao.getItem().getTitulo().getClasse().getValorDiaria();

        locacao.setDataDevolucao(dataDevolucao);
        locacao.setMulta(diaria.multiply(BigDecimal.valueOf(diasAtraso)));

        Item item = locacao.getItem();
        item.setDisponivel(true);
        itemRepository.save(item);

        return locacaoRepository.save(locacao);
    }

    @Transactional(readOnly = true)
    public List<Locacao> listarTodas() {
        return locacaoRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Transactional(readOnly = true)
    public Locacao buscarPorId(Long id) {
        return locacaoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Locação não encontrada"));
    }

    private void validarClienteHabilitado(Cliente cliente) {
        if (!cliente.isAtivo()) {
            throw new IllegalArgumentException("O cliente está inativo");
        }
        if (cliente.getTitular() != null && !cliente.getTitular().isAtivo()) {
            throw new IllegalArgumentException("O titular do cliente está inativo");
        }
    }
}
