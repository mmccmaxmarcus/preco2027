package br.com.reformapreco.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LeadRequest(
        @NotBlank String nome,
        @NotBlank @Email String email,
        @NotBlank String cnpj,
        String empresa) {
}
