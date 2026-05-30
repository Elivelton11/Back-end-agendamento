package com.elivelton.backend_flutter.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;


@Entity
@Table(name = "agendamentos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Agendamento {

    /**
     * Usa sequência explícita no PostgreSQL. Se a coluna for apenas INTEGER sem SERIAL/IDENTITY,
     * o driver pode não devolver a chave gerada e o Hibernate acusa "null identifier" após o INSERT.
     * O nome padrão do SERIAL em {@code agendamentos.id} costuma ser {@code agendamentos_id_seq}.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "agendamento_seq")
    @SequenceGenerator(
            name = "agendamento_seq",
            sequenceName = "agendamentos_id_seq",
            allocationSize = 1)
    private Long id;

    @Column(name = "data_agendamento", nullable = false)
    @JsonProperty("data_agendamento")
    private LocalDate dataAgendamento;

    /** Andar (ex.: "1", "2"). */
    @Column(name = "andar_assento", nullable = false, length = 50)
    @JsonProperty("andar_assento")
    private String andarAssento;

    /** Código do assento (ex.: "A1", "B2"). */
    @Column(name = "assento_assento", nullable = false, length = 50)
    @JsonProperty("assento_assento")
    private String assentoAssento;

    @Column(name = "usuario_email", nullable = false, length = 255)
    @JsonProperty("usuario_email")
    private String usuarioEmail;

    @Column(name = "coordenador_nome", length = 255)
    @JsonProperty("coordenador_nome")
    private String coordenadorNome;


    @Column(name = "status", nullable = false, length = 50)
    @JsonProperty("status")
    @Builder.Default
    private String status = "confirmado";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "empregado_id", nullable = false)
    @JsonIgnore
    private Empregado empregado;
}
