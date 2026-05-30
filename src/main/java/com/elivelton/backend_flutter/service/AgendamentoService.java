package com.elivelton.backend_flutter.service;

import com.elivelton.backend_flutter.Repository.AgendamentoRepository;
import com.elivelton.backend_flutter.model.Agendamento;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AgendamentoService {

    private final AgendamentoRepository repository;
    private final NotificacaoEmailService notificacaoEmailService;

    public AgendamentoService(AgendamentoRepository repository, NotificacaoEmailService notificacaoEmailService) {
        this.repository = repository;
        this.notificacaoEmailService = notificacaoEmailService;
    }

    @Transactional
    public Agendamento salvar(Agendamento agendamento) {
        return salvar(agendamento, null);
    }

    @Transactional
    public Agendamento salvar(Agendamento agendamento, Boolean notificarEmailNovaReserva) {
        if (repository.existsByDataAgendamentoAndAndarAssentoAndAssentoAssento(
                agendamento.getDataAgendamento(),
                agendamento.getAndarAssento(),
                agendamento.getAssentoAssento())) {
            throw new IllegalArgumentException("Este assento já está ocupado para esta data!");
        }
        Agendamento salvo = repository.save(agendamento);
        if (Boolean.TRUE.equals(notificarEmailNovaReserva) || Boolean.TRUE.equals(agendamento.getEmpregado().getNotificarEmailNovaReserva())) {
            notificacaoEmailService.onNovaReserva(agendamento.getEmpregado(), salvo);
        }
        return salvo;
    }

    public List<Agendamento> listarPorEmail(String email) {
        return repository.findByUsuarioEmail(email);
    }

    public List<Agendamento> listarPorPeriodo(LocalDate dataInicio, LocalDate dataFim, String coordenador) {
        if (coordenador != null && !coordenador.isBlank()) {
            return repository.findByDataAgendamentoBetweenAndCoordenadorNomeOrderByDataAgendamentoAsc(
                    dataInicio, dataFim, coordenador);
        }
        return repository.findByDataAgendamentoBetweenOrderByDataAgendamentoAsc(dataInicio, dataFim);
    }

    public long contarPorData(LocalDate data) {
        return repository.countByDataAgendamento(data);
    }

    public List<String> listarCoordenadores() {
        return repository.findDistinctCoordenadorNome();
    }

    /**
     * Retorna os códigos de assentos já ocupados para a data e andar informados.
     * O frontend usa essa lista para calcular os assentos disponíveis.
     */
    public List<String> assentosOcupados(LocalDate data, String andar) {
        return repository.findByDataAgendamentoAndAndarAssento(data, andar).stream()
                .map(Agendamento::getAssentoAssento)
                .collect(Collectors.toList());
    }

    @Transactional
    public void deletar(Long id, String usuarioEmail) {
        Agendamento a = repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Agendamento não encontrado"));
        if (!a.getUsuarioEmail().equalsIgnoreCase(usuarioEmail)) {
            throw new IllegalArgumentException("Agendamento não pertence ao usuário");
        }
        notificacaoEmailService.onReservaExcluida(a.getUsuarioEmail(), a);
        repository.delete(a);
    }
}

