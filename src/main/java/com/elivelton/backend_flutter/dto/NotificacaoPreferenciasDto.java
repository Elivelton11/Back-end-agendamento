package com.elivelton.backend_flutter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Preferências de e-mail (snake_case) — alinhado ao Flutter.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NotificacaoPreferenciasDto {

    @JsonProperty("notificar_email_nova_reserva")
    private Boolean notificarEmailNovaReserva;

    @JsonProperty("notificar_email_reserva_excluida")
    private Boolean notificarEmailReservaExcluida;

    @JsonProperty("notificar_email_lembrete_dia_anterior")
    private Boolean notificarEmailLembreteDiaAnterior;
}
