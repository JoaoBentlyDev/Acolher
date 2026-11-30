package br.com.consultorio.auth.dto;

import java.time.Instant;

public record LoginResponse(
    String token,
    String tipo,
    Instant expiraEm,
    ProfissionalResumoResponse profissional) {}
