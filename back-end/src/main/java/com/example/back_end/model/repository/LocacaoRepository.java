package com.example.back_end.model.repository;

import com.example.back_end.model.domain.Locacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface LocacaoRepository extends JpaRepository<Locacao, Long> {

    boolean existsByClienteId(Long clienteId);

    boolean existsByItemId(Long itemId);

    boolean existsByClienteIdAndDataDevolucaoIsNullAndDataDevolucaoPrevistaBefore(
            Long clienteId,
            LocalDate data
    );
}
