package com.elivelton.backend_flutter.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlterarSenhaRequest {

    @NotBlank(message = "senha atual é obrigatória")
    @JsonProperty("senha_atual")
    @JsonAlias({"senhaAtual", "current_password", "currentPassword"})
    private String senhaAtual;

    @NotBlank(message = "nova senha é obrigatória")
    @Size(min = 6, message = "nova senha deve ter pelo menos 6 caracteres")
    @JsonProperty("nova_senha")
    @JsonAlias({"novaSenha", "new_password", "newPassword", "password"})
    private String novaSenha;
}
