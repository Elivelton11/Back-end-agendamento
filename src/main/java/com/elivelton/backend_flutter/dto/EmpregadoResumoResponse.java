package com.elivelton.backend_flutter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Lista pública autenticada de empregados (sem senha/hash) para telas administrativas.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmpregadoResumoResponse {

    private Long id;

    private String email;

    @JsonProperty("nome_completo")
    private String nomeCompleto;

    private String coordenador;

    @JsonProperty("is_admin")
    private Boolean isAdmin;
}
