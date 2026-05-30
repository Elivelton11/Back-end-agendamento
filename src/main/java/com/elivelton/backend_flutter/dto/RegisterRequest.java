package com.elivelton.backend_flutter.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class RegisterRequest {

    @JsonProperty("id")
    private Long id;

    @NotBlank(message = "nome_completo é obrigatório")
    @JsonProperty("nome_completo")
    @JsonAlias({"nomeCompleto"})
    private String nomeCompleto;

    @NotBlank(message = "email é obrigatório")
    @Email(message = "email inválido")
    @JsonProperty("email")
    private String email;

    @JsonProperty("coordenador")
    private String coordenador;

    @NotBlank(message = "password é obrigatório")
    @Size(min = 6, message = "senha deve ter pelo menos 6 caracteres")
    @JsonProperty("password")
    @JsonAlias({"senha"})
    private String password;
}
