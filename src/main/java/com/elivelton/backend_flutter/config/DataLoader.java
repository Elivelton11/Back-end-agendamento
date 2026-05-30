package com.elivelton.backend_flutter.config;

import com.elivelton.backend_flutter.Repository.EmpregadoRepository;
import com.elivelton.backend_flutter.model.Empregado;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final EmpregadoRepository empregadoRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public DataLoader(EmpregadoRepository empregadoRepository,
                       PasswordEncoder passwordEncoder,
                       JdbcTemplate jdbcTemplate) {
        this.empregadoRepository = empregadoRepository;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        // Preferências de notificação (entidade Java); Hibernate nem sempre adiciona colunas em bases antigas.
        jdbcTemplate.execute(
                "ALTER TABLE empregados ADD COLUMN IF NOT EXISTS notificar_email_nova_reserva boolean NOT NULL DEFAULT false");
        jdbcTemplate.execute(
                "ALTER TABLE empregados ADD COLUMN IF NOT EXISTS notificar_email_reserva_excluida boolean NOT NULL DEFAULT false");
        jdbcTemplate.execute(
                "ALTER TABLE empregados ADD COLUMN IF NOT EXISTS notificar_email_lembrete_dia_anterior boolean NOT NULL DEFAULT false");

        // Índices para melhorar performance de queries
        jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_agendamentos_data ON agendamentos(data_agendamento)");
        jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_agendamentos_email ON agendamentos(usuario_email)");
        jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_agendamentos_coordenador ON agendamentos(coordenador_nome)");
        jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_agendamentos_data_andar ON agendamentos(data_agendamento, andar_assento)");
        jdbcTemplate.execute("CREATE INDEX IF NOT EXISTS idx_empregados_email ON empregados(email)");

        // Garante que a coluna id use uma sequência que o Hibernate consiga recuperar após INSERT.
        jdbcTemplate.execute("CREATE SEQUENCE IF NOT EXISTS empregados_id_seq INCREMENT BY 1");
        jdbcTemplate.execute("ALTER TABLE empregados ALTER COLUMN id SET DEFAULT nextval('empregados_id_seq')");
        Integer maxId = jdbcTemplate.queryForObject("SELECT COALESCE(MAX(id), 0) FROM empregados", Integer.class);
        if (maxId == null || maxId == 0) {
            maxId = 1;
        }
        // nextval() deve continuar a partir do maior id existente.
        jdbcTemplate.execute("SELECT setval('empregados_id_seq', " + maxId + ", true)");

        if (empregadoRepository.count() == 0) {
            Empregado admin = Empregado.builder()
                    .email("admin@exemplo.com")
                    .senhaHash(passwordEncoder.encode("admin123"))
                    .nomeCompleto("Administrador")
                    .coordenador("TI")
                    .admin(true)
                    .build();
            empregadoRepository.save(admin);
        }

        // Criar usuário específico se não existir
        if (!empregadoRepository.existsByEmailIgnoreCase("Elivelton.Padilha@thomsonreuters.com")) {
            jdbcTemplate.update(
                "INSERT INTO empregados (id, email, senha_hash, nome_completo, coordenador, admin, notificar_email_nova_reserva, notificar_email_reserva_excluida, notificar_email_lembrete_dia_anterior) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                6127436L,
                "Elivelton.Padilha@thomsonreuters.com",
                passwordEncoder.encode("Dominio@133"),
                "Elivelton Cardoso Padilha",
                "Vitoria Correa",
                true,
                false,
                false,
                false
            );
        }
    }
}
