package br.com.consultorio.questionario.dto;

import java.time.Instant;
import java.util.UUID;

public record QuestionarioResponse(UUID id, String titulo, Instant aplicadoEm, String conteudo) {}
