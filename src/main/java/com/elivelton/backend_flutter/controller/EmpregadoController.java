package com.elivelton.backend_flutter.controller;

import com.elivelton.backend_flutter.Repository.EmpregadoRepository;
import com.elivelton.backend_flutter.dto.EmpregadoResumoResponse;
import com.elivelton.backend_flutter.dto.LoginResponse;
import com.elivelton.backend_flutter.dto.MeResponse;
import com.elivelton.backend_flutter.dto.NotificacaoPreferenciasDto;
import com.elivelton.backend_flutter.dto.RegisterRequest;
import com.elivelton.backend_flutter.model.Empregado;
import com.elivelton.backend_flutter.service.AuthService;
import com.elivelton.backend_flutter.service.EmpregadoNotificacaoPreferenciasService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * POST /api/empregados — cadastro público.
 * GET /api/empregados — lista usuários (JWT), para telas como agendamento fixo.
 * GET /api/empregados/me — perfil do usuário logado.
 */
@RestController
@RequestMapping("/api/empregados")
@CrossOrigin(origins = "*")
public class EmpregadoController {

    private final EmpregadoRepository empregadoRepository;
    private final AuthService authService;
    private final EmpregadoNotificacaoPreferenciasService notificacaoPreferenciasService;

    public EmpregadoController(EmpregadoRepository empregadoRepository,
                               AuthService authService,
                               EmpregadoNotificacaoPreferenciasService notificacaoPreferenciasService) {
        this.empregadoRepository = empregadoRepository;
        this.authService = authService;
        this.notificacaoPreferenciasService = notificacaoPreferenciasService;
    }

    @PostMapping
    public ResponseEntity<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    /**
     * Lista todos os empregados (sem senha). Exige autenticação — o app deve enviar Bearer token.
     */
    @GetMapping
    public ResponseEntity<List<EmpregadoResumoResponse>> listar() {
        List<EmpregadoResumoResponse> lista = empregadoRepository.findAll().stream()
                .map(e -> EmpregadoResumoResponse.builder()
                        .id(e.getId())
                        .email(e.getEmail())
                        .nomeCompleto(e.getNomeCompleto())
                        .coordenador(e.getCoordenador())
                        .isAdmin(e.getAdmin())
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(lista);
    }

    @GetMapping("/me/notificacoes")
    public ResponseEntity<NotificacaoPreferenciasDto> notificacoesGet(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(notificacaoPreferenciasService.obterPorEmailUsuario(userDetails.getUsername()));
    }

    /**
     * Atualiza preferências. Aceita PUT (contrato do Flutter), POST e PATCH por compatibilidade.
     */
    @RequestMapping(
            value = "/me/notificacoes",
            method = {RequestMethod.PUT, RequestMethod.POST, RequestMethod.PATCH})
    public ResponseEntity<NotificacaoPreferenciasDto> notificacoesPut(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody NotificacaoPreferenciasDto body) {
        if (userDetails == null) {
            return ResponseEntity.status(401).build();
        }
        return ResponseEntity.ok(notificacaoPreferenciasService.atualizar(userDetails.getUsername(), body));
    }

    @GetMapping("/me")
    public ResponseEntity<MeResponse> me(@AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(401).build();
        }
        Optional<Empregado> empregado = empregadoRepository.findByEmailIgnoreCase(userDetails.getUsername());
        if (empregado.isEmpty()) {
            return ResponseEntity.status(404).build();
        }
        Empregado e = empregado.get();
        MeResponse response = MeResponse.builder()
                .id(e.getId())
                .email(e.getEmail())
                .nomeCompleto(e.getNomeCompleto())
                .coordenador(e.getCoordenador())
                .isAdmin(e.getAdmin())
                .build();
        return ResponseEntity.ok(response);
    }

    @PostMapping("/update")
    public ResponseEntity<MeResponse> update(@RequestBody MeResponse request) {
        Optional<Empregado> empregado = empregadoRepository.findByEmailIgnoreCase(request.getEmail());
        if (empregado.isEmpty()) {
            return ResponseEntity.status(404).build();
        }
        Empregado e = empregado.get();
        e.setNomeCompleto(request.getNomeCompleto());
        e.setCoordenador(request.getCoordenador());
        empregadoRepository.save(e);
        return ResponseEntity.ok(MeResponse.builder()
                .id(e.getId())
                .email(e.getEmail())
                .nomeCompleto(e.getNomeCompleto())
                .coordenador(e.getCoordenador())
                .isAdmin(e.getAdmin())
                .build());
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!empregadoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        empregadoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
    
}
