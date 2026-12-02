package com.example.back_end.model.service;

import com.example.back_end.model.domain.Classe;
import com.example.back_end.model.domain.Cliente;
import com.example.back_end.model.domain.Diretor;
import com.example.back_end.model.domain.Item;
import com.example.back_end.model.domain.Locacao;
import com.example.back_end.model.domain.Titulo;
import com.example.back_end.model.repository.ClasseRepository;
import com.example.back_end.model.repository.ClienteRepository;
import com.example.back_end.model.repository.DiretorRepository;
import com.example.back_end.model.repository.ItemRepository;
import com.example.back_end.model.repository.TituloRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@Transactional
class LocacaoServiceTests {

    @Autowired private LocacaoService locacaoService;
    @Autowired private ClienteService clienteService;
    @Autowired private ClienteRepository clienteRepository;
    @Autowired private ItemRepository itemRepository;
    @Autowired private TituloRepository tituloRepository;
    @Autowired private DiretorRepository diretorRepository;
    @Autowired private ClasseRepository classeRepository;

    private Cliente titular;
    private Item item;

    @BeforeEach
    void prepararCenario() {
        Diretor diretor = diretorRepository.save(new Diretor("Walter Salles"));
        Classe classe = classeRepository.save(new Classe("Lançamento", new BigDecimal("5.00")));
        Titulo titulo = tituloRepository.save(new Titulo("Central do Brasil", 1998, "Drama", diretor, classe));
        item = itemRepository.save(new Item("DVD-T1", "DVD", LocalDate.now().minusDays(1), true, titulo));
        titular = clienteRepository.save(new Cliente("Maria", null, "TITULAR", null, true));
    }

    private Locacao pedido(Cliente cliente, Item itemLocado) {
        Locacao pedido = new Locacao();
        pedido.setCliente(cliente);
        pedido.setItem(itemLocado);
        return pedido;
    }

    @Test
    void deveLocarEMarcarItemIndisponivel() {
        LocalDate hoje = LocalDate.of(2026, 12, 2);
        Locacao locacao = locacaoService.locar(pedido(titular, item), hoje);

        assertEquals(hoje.plusDays(3), locacao.getDataDevolucaoPrevista());
        assertEquals(0, new BigDecimal("15.00").compareTo(locacao.getValorLocacao()));
        assertFalse(itemRepository.findById(item.getId()).orElseThrow().isDisponivel());
    }

    @Test
    void naoDeveLocarItemIndisponivel() {
        locacaoService.locar(pedido(titular, item));

        assertThrows(IllegalArgumentException.class, () -> locacaoService.locar(pedido(titular, item)));
    }

    @Test
    void naoDeveLocarParaDependenteDeTitularInativo() {
        Cliente dependente = clienteService.cadastrar(
                new Cliente("Filho", null, "DEPENDENTE", titular, true));
        titular.setAtivo(false);
        clienteRepository.save(titular);

        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> locacaoService.locar(pedido(dependente, item)));
        assertEquals("O titular do cliente está inativo", erro.getMessage());
    }

    @Test
    void deveDevolverNoPrazoSemMultaELiberarItem() {
        LocalDate hoje = LocalDate.of(2026, 12, 2);
        Locacao locacao = locacaoService.locar(pedido(titular, item), hoje);

        Locacao devolvida = locacaoService.devolver(locacao.getId(), hoje.plusDays(3));

        assertEquals(0, BigDecimal.ZERO.compareTo(devolvida.getMulta()));
        assertTrue(itemRepository.findById(item.getId()).orElseThrow().isDisponivel());
    }

    @Test
    void deveCobrarMultaPorDiaDeAtraso() {
        LocalDate hoje = LocalDate.of(2026, 12, 2);
        Locacao locacao = locacaoService.locar(pedido(titular, item), hoje);

        Locacao devolvida = locacaoService.devolver(locacao.getId(), hoje.plusDays(5));

        assertEquals(0, new BigDecimal("10.00").compareTo(devolvida.getMulta()));
    }

    @Test
    void naoDeveDevolverDuasVezes() {
        Locacao locacao = locacaoService.locar(pedido(titular, item));
        locacaoService.devolver(locacao.getId());

        assertThrows(IllegalArgumentException.class, () -> locacaoService.devolver(locacao.getId()));
    }

    @Test
    void naoDeveLocarParaClienteComDevolucaoEmAtraso() {
        locacaoService.locar(pedido(titular, item), LocalDate.now().minusDays(10));
        Item outro = itemRepository.save(
                new Item("DVD-T2", "DVD", LocalDate.now().minusDays(1), true, item.getTitulo()));

        IllegalArgumentException erro = assertThrows(
                IllegalArgumentException.class,
                () -> locacaoService.locar(pedido(titular, outro)));
        assertEquals("O cliente possui devoluções em atraso", erro.getMessage());
    }

    @Test
    void naoDeveCadastrarDependenteSemTitular() {
        assertThrows(IllegalArgumentException.class,
                () -> clienteService.cadastrar(new Cliente("Filho", null, "DEPENDENTE", null, true)));
    }
}
