package br.com.consultorio.paciente.dto;

import br.com.consultorio.paciente.Sexo;
import java.time.LocalDate;
import java.util.UUID;

/** Projeção JPQL enxuta usada na listagem paginada para evitar consultas N+1. */
public record PacienteResumoRow(
    UUID id, String nome, LocalDate dataNascimento, String telefone, Sexo sexo) {}
