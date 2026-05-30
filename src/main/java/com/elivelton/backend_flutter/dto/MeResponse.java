package com.elivelton.backend_flutter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Resposta do GET /api/empregados/me (dados do usuário logado).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MeResponse {

    private Long id;
    private String email;

    @JsonProperty("nome_completo")
    private String nomeCompleto;

    private String coordenador;

    @JsonProperty("is_admin")
    private Boolean isAdmin;

    private String senhaHash;

}
