package com.elivelton.backend_flutter.controller;

import com.elivelton.backend_flutter.dto.AgendamentoCreateDto;
import com.elivelton.backend_flutter.model.Agendamento;
import com.elivelton.backend_flutter.model.Empregado;
import com.elivelton.backend_flutter.Repository.EmpregadoRepository;
import com.elivelton.backend_flutter.service.AgendamentoService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * API de agendamentos compatível com o frontend Dart.
 * Todas as rotas exigem autenticação (JWT).
 */
@RestController
@RequestMapping("/api/agendamentos")
@CrossOrigin(origins = "*")
public class AgendamentoController {

    private final AgendamentoService service;
    private final EmpregadoRepository empregadoRepository;

    public AgendamentoController(AgendamentoService service, EmpregadoRepository empregadoRepository) {
        this.service = service;
        this.empregadoRepository = empregadoRepository;
    }

    @PostMapping
    public ResponseEntity<Agendamento> criar(
            @RequestBody AgendamentoCreateDto dto,
            @AuthenticationPrincipal UserDetails userDetails) {
        if (dto.getDataAgendamento() == null
                || dto.getAndarAssento() == null || dto.getAndarAssento().isBlank()
                || dto.getAssentoAssento() == null || dto.getAssentoAssento().isBlank()) {
            throw new IllegalArgumentException(
                    "Informe data_agendamento, andar_assento e assento_assento (ou os equivalentes em camelCase).");
        }
        Empregado empregado = empregadoRepository.findByEmailIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new IllegalStateException("Usuário não encontrado"));
        String status = (dto.getStatus() != null && !dto.getStatus().isBlank())
                ? dto.getStatus().trim()
                : "confirmado";
        Agendamento agendamento = Agendamento.builder()
                .dataAgendamento(dto.getDataAgendamento())
                .andarAssento(dto.getAndarAssento().trim())
                .assentoAssento(dto.getAssentoAssento().trim())
                .usuarioEmail(empregado.getEmail())
                .coordenadorNome(empregado.getCoordenador())
                .status(status)
                .empregado(empregado)
                .build();
        return ResponseEntity.ok(service.salvar(agendamento, dto.getNotificarEmailNovaReserva()));
    }

    @GetMapping
    public ResponseEntity<List<Agendamento>> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataInicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataFim,
            @RequestParam(required = false) String coordenador,
            @AuthenticationPrincipal UserDetails userDetails) {
        if (dataInicio != null && dataFim != null) {
            return ResponseEntity.ok(service.listarPorPeriodo(dataInicio, dataFim, coordenador));
        }
        return ResponseEntity.ok(service.listarPorEmail(userDetails.getUsername()));
    }

    @GetMapping("/contar")
    public ResponseEntity<Long> contar(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        return ResponseEntity.ok(service.contarPorData(data));
    }

    @GetMapping("/assentos-disponiveis")
    public ResponseEntity<List<String>> assentosOcupados(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            @RequestParam String andar) {
        return ResponseEntity.ok(service.assentosOcupados(data, andar));
    }

    @GetMapping("/coordenadores")
    public ResponseEntity<List<String>> coordenadores() {
        return ResponseEntity.ok(service.listarCoordenadores());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails) {
        service.deletar(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
