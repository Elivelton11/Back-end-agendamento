package com.elivelton.backend_flutter.Repository;

import com.elivelton.backend_flutter.model.Agendamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    List<Agendamento> findByUsuarioEmail(String email);

    boolean existsByDataAgendamentoAndAndarAssentoAndAssentoAssento(
            LocalDate data, String andarAssento, String assentoAssento);

    List<Agendamento> findByDataAgendamentoBetweenOrderByDataAgendamentoAsc(
            LocalDate dataInicio, LocalDate dataFim);

    List<Agendamento> findByDataAgendamentoBetweenAndCoordenadorNomeOrderByDataAgendamentoAsc(
            LocalDate dataInicio, LocalDate dataFim, String coordenadorNome);

    long countByDataAgendamento(LocalDate data);

    List<Agendamento> findByDataAgendamentoAndAndarAssento(LocalDate data, String andarAssento);

    List<Agendamento> findByDataAgendamento(LocalDate data);

    // Versão com paginação para otimizar memória em grandes volumes
    Page<Agendamento> findByDataAgendamento(LocalDate data, Pageable pageable);

    Page<Agendamento> findByDataAgendamentoBetweenOrderByDataAgendamentoAsc(
            LocalDate dataInicio, LocalDate dataFim, Pageable pageable);

    Page<Agendamento> findByDataAgendamentoBetweenAndCoordenadorNomeOrderByDataAgendamentoAsc(
            LocalDate dataInicio, LocalDate dataFim, String coordenadorNome, Pageable pageable);

    @Query("SELECT DISTINCT a.coordenadorNome FROM Agendamento a WHERE a.coordenadorNome IS NOT NULL AND a.coordenadorNome <> '' ORDER BY a.coordenadorNome")
    List<String> findDistinctCoordenadorNome();
}
