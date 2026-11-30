package br.com.consultorio.auth;

import java.util.UUID;

public record ProfissionalPrincipal(UUID id, String email, String nome) {}
