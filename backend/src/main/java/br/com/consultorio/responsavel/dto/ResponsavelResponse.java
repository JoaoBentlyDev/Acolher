package br.com.consultorio.responsavel.dto;

import br.com.consultorio.paciente.Sexo;
import java.time.LocalDate;

public record ResponsavelResponse(
    String nome,
    String cpf,
    String rg,
    LocalDate dataNascimento,
    String endereco,
    String telefone,
    Sexo sexo,
    String email) {}
