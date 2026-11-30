package br.com.consultorio.anotacao.dto;

import jakarta.validation.constraints.NotBlank;

public record AnotacaoRequest(
    @NotBlank(message = "O texto da anotação é obrigatório.") String texto) {}
