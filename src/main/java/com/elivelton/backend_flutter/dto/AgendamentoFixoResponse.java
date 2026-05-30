package com.elivelton.backend_flutter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgendamentoFixoResponse {

    private Long id;

    @JsonProperty("dia_semana")
    private Integer diaSemana;

    private String andar;

    private String assento;

    @JsonProperty("empregado_id")
    private Long empregadoId;

    @JsonProperty("nome_completo")
    private String nomeCompleto;

    private String email;
}
