package com.elivelton.backend_flutter.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

/**
 * Assento fixo por dia da semana (DateTime.weekday: 1 = segunda … 7 = domingo).
 */
@Entity
@Table(
        name = "agendamentos_fixos",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_fixo_empregado_dia", columnNames = {"empregado_id", "dia_semana"}),
                @UniqueConstraint(name = "uk_fixo_dia_andar_assento", columnNames = {"dia_semana", "andar", "assento"})
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgendamentoFixo {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "agendamento_fixo_seq")
    @SequenceGenerator(
            name = "agendamento_fixo_seq",
            sequenceName = "agendamentos_fixos_id_seq",
            allocationSize = 1)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empregado_id", nullable = false)
    @JsonIgnore
    private Empregado empregado;

    @Column(name = "dia_semana", nullable = false)
    @JsonProperty("dia_semana")
    private Integer diaSemana;

    @Column(nullable = false, length = 50)
    private String andar;

    @Column(nullable = false, length = 50)
    private String assento;
}
