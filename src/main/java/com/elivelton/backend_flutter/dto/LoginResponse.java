package com.elivelton.backend_flutter.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Resposta do login compatível com o frontend Dart (token, nomeCompleto, coordenador, isAdmin).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {

    private String token;

    @JsonProperty("user_id")
    private Long userId;

    private String email;

    @JsonProperty("nome_completo")
    private String nomeCompleto;

    private String coordenador;

    @JsonProperty("is_admin")
    private Boolean isAdmin;
}
