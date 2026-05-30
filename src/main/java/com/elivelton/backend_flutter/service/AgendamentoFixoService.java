package com.elivelton.backend_flutter.service;

import com.elivelton.backend_flutter.Repository.AgendamentoFixoRepository;
import com.elivelton.backend_flutter.Repository.EmpregadoRepository;
import com.elivelton.backend_flutter.dto.AgendamentoFixoCreateDto;
import com.elivelton.backend_flutter.dto.AgendamentoFixoResponse;
import com.elivelton.backend_flutter.model.AgendamentoFixo;
import com.elivelton.backend_flutter.model.Empregado;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AgendamentoFixoService {

    private final AgendamentoFixoRepository repository;
    private final EmpregadoRepository empregadoRepository;

    public AgendamentoFixoService(AgendamentoFixoRepository repository, EmpregadoRepository empregadoRepository) {
        this.repository = repository;
        this.empregadoRepository = empregadoRepository;
    }

    @Transactional(readOnly = true)
    public List<AgendamentoFixoResponse> listar() {
        return repository.findAllWithEmpregado().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public AgendamentoFixoResponse criar(AgendamentoFixoCreateDto dto) {
        if (dto.getEmpregadoId() == null || dto.getEmpregadoId().isBlank()) {
            throw new IllegalArgumentException("empregado_id é obrigatório");
        }
        if (dto.getDiaSemana() == null || dto.getDiaSemana() < 1 || dto.getDiaSemana() > 7) {
            throw new IllegalArgumentException("dia_semana deve ser entre 1 e 7");
        }
        if (dto.getAndar() == null || dto.getAndar().isBlank()
                || dto.getAssento() == null || dto.getAssento().isBlank()) {
            throw new IllegalArgumentException("andar e assento são obrigatórios");
        }
        long empId;
        try {
            empId = Long.parseLong(dto.getEmpregadoId().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("empregado_id inválido");
        }
        Empregado emp = empregadoRepository.findById(empId)
                .orElseThrow(() -> new IllegalArgumentException("Empregado não encontrado"));

        String andar = dto.getAndar().trim();
        String assento = dto.getAssento().trim();

        if (repository.existsByEmpregado_IdAndDiaSemana(empId, dto.getDiaSemana())) {
            throw new IllegalArgumentException("Este usuário já possui assento fixo neste dia da semana");
        }
        if (repository.existsByDiaSemanaAndAndarAndAssento(dto.getDiaSemana(), andar, assento)) {
            throw new IllegalArgumentException("Este assento já está reservado para outro usuário neste dia");
        }

        AgendamentoFixo fixo = AgendamentoFixo.builder()
                .empregado(emp)
                .diaSemana(dto.getDiaSemana())
                .andar(andar)
                .assento(assento)
                .build();
        try {
            repository.save(fixo);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("Conflito: assento ou usuário já vinculado neste dia");
        }
        return toResponse(fixo);
    }

    @Transactional
    public void remover(Long id) {
        if (!repository.existsById(id)) {
            throw new IllegalArgumentException("Vínculo não encontrado");
        }
        repository.deleteById(id);
    }

    private AgendamentoFixoResponse toResponse(AgendamentoFixo f) {
        Empregado e = f.getEmpregado();
        return AgendamentoFixoResponse.builder()
                .id(f.getId())
                .diaSemana(f.getDiaSemana())
                .andar(f.getAndar())
                .assento(f.getAssento())
                .empregadoId(e != null ? e.getId() : null)
                .nomeCompleto(e != null ? e.getNomeCompleto() : null)
                .email(e != null ? e.getEmail() : null)
                .build();
    }
}
