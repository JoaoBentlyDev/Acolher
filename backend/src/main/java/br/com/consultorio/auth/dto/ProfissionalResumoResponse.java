package br.com.consultorio.auth.dto;

import java.util.UUID;

public record ProfissionalResumoResponse(UUID id, String nome, String email) {}
