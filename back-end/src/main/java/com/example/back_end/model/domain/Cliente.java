package com.example.back_end.model.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.Objects;

@Entity
@Table(name = "clientes")
@Schema(description = "Cliente da videolocadora, que pode ser titular ou dependente de um titular")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(description = "Identificador gerado pelo sistema", example = "1")
    private Long id;

    @Column(nullable = false, length = 120)
    @Schema(description = "Nome completo do cliente", example = "Maria da Silva")
    private String nome;

    @Column(length = 20)
    @Schema(description = "Telefone para contato", example = "(11) 99999-0000")
    private String telefone;

    @Column(nullable = false, length = 20)
    @Schema(description = "Tipo do cliente", example = "TITULAR", allowableValues = {"TITULAR", "DEPENDENTE"})
    private String tipo;

    @ManyToOne
    @JoinColumn(name = "titular_id")
    @Schema(description = "Titular responsável (obrigatório apenas para dependentes)")
    private Cliente titular;

    @Column(nullable = false)
    @Schema(description = "Indica se o cliente está habilitado a locar", example = "true")
    private boolean ativo = true;

    @JsonCreator
    public Cliente() {
    }

    public Cliente(String nome, String telefone, String tipo, Cliente titular, boolean ativo) {
        this.nome = nome;
        this.telefone = telefone;
        this.tipo = tipo;
        this.titular = titular;
        this.ativo = ativo;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public Cliente getTitular() {
        return titular;
    }

    public void setTitular(Cliente titular) {
        this.titular = titular;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof Cliente outro)) {
            return false;
        }
        return id != null && Objects.equals(id, outro.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
