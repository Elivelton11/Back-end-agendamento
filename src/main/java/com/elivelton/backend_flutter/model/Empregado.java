package com.elivelton.backend_flutter.model;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

/**
 * Entidade do empregado (usuário do sistema).
 * Usada para login e para vincular agendamentos ao usuário logado.
 */
@Entity
@Table(name = "empregados")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Empregado {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "empregados_seq")
    @SequenceGenerator(
            name = "empregados_seq",
            sequenceName = "empregados_id_seq",
            allocationSize = 1)
    private Long id;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "senha_hash", nullable = false, length = 255)
    @JsonIgnore
    private String senhaHash;

    @Column(name = "nome_completo", nullable = false, length = 255)
    private String nomeCompleto;

    @Column(name = "coordenador", length = 255)
    private String coordenador;

    @Column(nullable = false)
    @Builder.Default
    private Boolean admin = false;

    @Column(name = "notificar_email_nova_reserva", nullable = false)
    @Builder.Default
    private Boolean notificarEmailNovaReserva = false;

    @Column(name = "notificar_email_reserva_excluida", nullable = false)
    @Builder.Default
    private Boolean notificarEmailReservaExcluida = false;

    @Column(name = "notificar_email_lembrete_dia_anterior", nullable = false)
    @Builder.Default
    private Boolean notificarEmailLembreteDiaAnterior = false;

    @OneToMany(mappedBy = "empregado", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonIgnore
    private List<Agendamento> agendamentos;
}
