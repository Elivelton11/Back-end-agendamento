package com.elivelton.backend_flutter.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * Corpo do POST para criar vínculo fixo (compatível com o Flutter).
 */
@Data
public class AgendamentoFixoCreateDto {

    @JsonProperty("empregado_id")
    @JsonAlias({"empregadoId"})
    private String empregadoId;

    @JsonProperty("dia_semana")
    @JsonAlias({"diaSemana"})
    private Integer diaSemana;

    private String andar;

    private String assento;
}
