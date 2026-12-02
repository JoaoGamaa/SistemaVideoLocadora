package com.example.back_end.model.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "locacoes")
@Schema(description = "Locação de um item por um cliente, com sua devolução")
public class Locacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador gerado pelo sistema", example = "1")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    @Schema(description = "Cliente que realizou a locação")
    private Cliente cliente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    @Schema(description = "Exemplar locado")
    private Item item;

    @Column(name = "data_locacao", nullable = false)
    @Schema(description = "Data em que o item foi retirado", example = "2026-12-02")
    private LocalDate dataLocacao;

    @Column(name = "data_devolucao_prevista", nullable = false)
    @Schema(description = "Data limite para devolver sem multa", example = "2026-12-05")
    private LocalDate dataDevolucaoPrevista;

    @Column(name = "data_devolucao")
    @Schema(description = "Data em que o item foi devolvido; vazia enquanto estiver em aberto")
    private LocalDate dataDevolucao;

    @Column(name = "valor_locacao", nullable = false, precision = 10, scale = 2)
    @Schema(description = "Valor da locação (diária da classe x dias do prazo)", example = "12.00")
    private BigDecimal valorLocacao;

    @Column(nullable = false, precision = 10, scale = 2)
    @Schema(description = "Multa por atraso, calculada na devolução", example = "0.00")
    private BigDecimal multa = BigDecimal.ZERO;

    public Locacao() {
    }

    public Locacao(
            Cliente cliente,
            Item item,
            LocalDate dataLocacao,
            LocalDate dataDevolucaoPrevista,
            BigDecimal valorLocacao
    ) {
        this.cliente = cliente;
        this.item = item;
        this.dataLocacao = dataLocacao;
        this.dataDevolucaoPrevista = dataDevolucaoPrevista;
        this.valorLocacao = valorLocacao;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }

    public LocalDate getDataLocacao() {
        return dataLocacao;
    }

    public void setDataLocacao(LocalDate dataLocacao) {
        this.dataLocacao = dataLocacao;
    }

    public LocalDate getDataDevolucaoPrevista() {
        return dataDevolucaoPrevista;
    }

    public void setDataDevolucaoPrevista(LocalDate dataDevolucaoPrevista) {
        this.dataDevolucaoPrevista = dataDevolucaoPrevista;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public void setDataDevolucao(LocalDate dataDevolucao) {
        this.dataDevolucao = dataDevolucao;
    }

    public BigDecimal getValorLocacao() {
        return valorLocacao;
    }

    public void setValorLocacao(BigDecimal valorLocacao) {
        this.valorLocacao = valorLocacao;
    }

    public BigDecimal getMulta() {
        return multa;
    }

    public void setMulta(BigDecimal multa) {
        this.multa = multa;
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof Locacao outra)) {
            return false;
        }
        return id != null && Objects.equals(id, outra.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
