package br.com.reformapreco.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PedidoRequest(
        @NotBlank @Email String email,
        @NotBlank String cnpj,
        @Valid SimulacaoEntrada simulacao) {
}
