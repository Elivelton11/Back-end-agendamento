package com.elivelton.backend_flutter.controller;

import com.elivelton.backend_flutter.dto.AgendamentoFixoCreateDto;
import com.elivelton.backend_flutter.dto.AgendamentoFixoResponse;
import com.elivelton.backend_flutter.service.AgendamentoFixoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agendamentos-fixos")
@CrossOrigin(origins = "*")
public class AgendamentoFixoController {

    private final AgendamentoFixoService service;

    public AgendamentoFixoController(AgendamentoFixoService service) {
        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<AgendamentoFixoResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @PostMapping
    public ResponseEntity<AgendamentoFixoResponse> criar(@RequestBody AgendamentoFixoCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.criar(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        service.remover(id);
        return ResponseEntity.noContent().build();
    }
}
