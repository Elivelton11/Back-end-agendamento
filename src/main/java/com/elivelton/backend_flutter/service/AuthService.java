package com.elivelton.backend_flutter.service;

import com.elivelton.backend_flutter.Repository.EmpregadoRepository;
import com.elivelton.backend_flutter.dto.AlterarSenhaRequest;
import com.elivelton.backend_flutter.dto.LoginRequest;
import com.elivelton.backend_flutter.dto.LoginResponse;
import com.elivelton.backend_flutter.dto.RegisterRequest;
import com.elivelton.backend_flutter.model.Empregado;
import com.elivelton.backend_flutter.security.JwtTokenProvider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final EmpregadoRepository empregadoRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final JdbcTemplate jdbcTemplate;

    public AuthService(EmpregadoRepository empregadoRepository,
                       PasswordEncoder passwordEncoder,
                       JwtTokenProvider jwtTokenProvider,
                       JdbcTemplate jdbcTemplate) {
        this.empregadoRepository = empregadoRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.jdbcTemplate = jdbcTemplate;
    }

    public LoginResponse login(LoginRequest request) {
        String email = request.getEmail() != null ? request.getEmail().trim() : "";
        Empregado empregado = empregadoRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BadCredentialsException("E-mail ou senha inválidos"));
        if (!passwordEncoder.matches(request.getPassword(), empregado.getSenhaHash())) {
            throw new BadCredentialsException("E-mail ou senha inválidos");
        }
        String token = jwtTokenProvider.generateToken(empregado.getEmail());
        return LoginResponse.builder()
                .token(token)
                .userId(empregado.getId())
                .email(empregado.getEmail())
                .nomeCompleto(empregado.getNomeCompleto())
                .coordenador(empregado.getCoordenador())
                .isAdmin(empregado.getAdmin())
                .build();
    }

    /**
     * Cria um novo empregado com senha em BCrypt. Novo usuário não é admin.
     * Após salvar, devolve o mesmo formato do login (token JWT) para o app já entrar logado.
     */
    public LoginResponse register(RegisterRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        if (empregadoRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("E-mail já cadastrado");
        }
        if (request.getId() != null && empregadoRepository.existsById(request.getId())) {
            throw new IllegalArgumentException("ID já cadastrado");
        }

        String nomeCompleto = request.getNomeCompleto().trim();
        String coordenador = request.getCoordenador() != null ? request.getCoordenador().trim() : null;
        String senhaHash = passwordEncoder.encode(request.getPassword());

        if (request.getId() != null) {
            long requestedId = request.getId();
            jdbcTemplate.update(
                    "INSERT INTO empregados (id, email, senha_hash, nome_completo, coordenador, admin, notificar_email_nova_reserva, notificar_email_reserva_excluida, notificar_email_lembrete_dia_anterior) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    requestedId,
                    email,
                    senhaHash,
                    nomeCompleto,
                    coordenador,
                    false,
                    false,
                    false,
                    false
            );

            Long currentSeq = jdbcTemplate.queryForObject("SELECT last_value FROM empregados_id_seq", Long.class);
            if (currentSeq == null || requestedId >= currentSeq) {
                jdbcTemplate.execute("SELECT setval('empregados_id_seq', " + requestedId + ", true)");
            }

            String token = jwtTokenProvider.generateToken(email);
            return LoginResponse.builder()
                    .token(token)
                    .userId(requestedId)
                    .email(email)
                    .nomeCompleto(nomeCompleto)
                    .coordenador(coordenador)
                    .isAdmin(false)
                    .build();
        }

        Empregado novo = Empregado.builder()
                .email(email)
                .senhaHash(senhaHash)
                .nomeCompleto(nomeCompleto)
                .coordenador(coordenador)
                .admin(false)
                .build();
        empregadoRepository.save(novo);
        String token = jwtTokenProvider.generateToken(novo.getEmail());
        return LoginResponse.builder()
                .token(token)
                .userId(novo.getId())
                .email(novo.getEmail())
                .nomeCompleto(novo.getNomeCompleto())
                .coordenador(novo.getCoordenador())
                .isAdmin(novo.getAdmin())
                .build();
    }

    public void alterarSenha(String emailUsuario, AlterarSenhaRequest request) {
        Empregado empregado = empregadoRepository.findByEmailIgnoreCase(emailUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));
        if (!passwordEncoder.matches(request.getSenhaAtual(), empregado.getSenhaHash())) {
            throw new IllegalArgumentException("Senha atual incorreta");
        }
        empregado.setSenhaHash(passwordEncoder.encode(request.getNovaSenha()));
        empregadoRepository.save(empregado);
    }
}
