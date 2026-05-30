package com.elivelton.backend_flutter.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.time.LocalDate;

/**
 * Corpo da requisição para criar agendamento.
 * O backend preenche usuario_email e coordenador_nome a partir do usuário logado.
 * <p>
 * Aceita snake_case (Dart/JSON comum) e camelCase (alguns clientes Flutter).
 */
@Data
public class AgendamentoCreateDto {

    @JsonProperty("data_agendamento")
    @JsonAlias({"dataAgendamento"})
    private LocalDate dataAgendamento;

    @JsonProperty("andar_assento")
    @JsonAlias({"andarAssento", "andar"})
    private String andarAssento;

    @JsonProperty("assento_assento")
    @JsonAlias({"assentoAssento", "assento", "codigo_assento"})
    private String assentoAssento;

    /** Opcional; se omitido, o backend grava {@code confirmado}. */
    @JsonProperty("status")
    @JsonAlias({"status"})
    private String status;

    @JsonProperty("notificar_email_nova_reserva")
    @JsonAlias({"notificarEmailNovaReserva"})
    private Boolean notificarEmailNovaReserva;
}
