package com.elivelton.backend_flutter.controller;
import com.elivelton.backend_flutter.dto.AlterarSenhaRequest;
import com.elivelton.backend_flutter.dto.LoginRequest;
import com.elivelton.backend_flutter.dto.LoginResponse;
import com.elivelton.backend_flutter.dto.RegisterRequest;
import com.elivelton.backend_flutter.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.Map;

/**
 * Login e logout para o app Flutter.
 * POST /api/auth/login → retorna token e dados do usuário.
 * POST /api/auth/logout → stateless; o cliente apenas descarta o token.
 * 
 * TODO: Implementar rate limiting para prevenir ataques de força bruta (ex.: 5 tentativas por minuto por IP).
 * Recomendação: Usar biblioteca como Bucket4j ou filtro customizado.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    /**
     * Cadastro público. Corpo JSON: nome_completo, email, coordenador (opcional), password.
     * Resposta igual ao login (token + dados) para o app já persistir a sessão.
     */
    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        LoginResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        return ResponseEntity.ok(Map.of("message", "ok"));
    }
    /**
     * Troca de senha do usuário logado. Corpo: senha_atual, nova_senha (snake_case ou aliases).
     * Requer Authorization: Bearer &lt;token&gt;.
     * Aceita POST, PUT e PATCH por compatibilidade.
     */
    @RequestMapping(
            value = "/alterar-senha",
            method = {RequestMethod.POST, RequestMethod.PUT, RequestMethod.PATCH})
    public ResponseEntity<Map<String, String>> alterarSenha(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AlterarSenhaRequest request) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        authService.alterarSenha(userDetails.getUsername(), request);
        return ResponseEntity.ok(Map.of("message", "ok"));
    }
}
