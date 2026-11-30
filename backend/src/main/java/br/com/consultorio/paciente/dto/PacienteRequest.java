package br.com.consultorio.paciente.dto;

import br.com.consultorio.common.constants.BusinessConstants;
import br.com.consultorio.common.validation.Cpf;
import br.com.consultorio.common.validation.Telefone;
import br.com.consultorio.paciente.Escolaridade;
import br.com.consultorio.paciente.Sexo;
import br.com.consultorio.responsavel.dto.ResponsavelRequest;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record PacienteRequest(
    @NotBlank(message = "Informe o nome completo do paciente.")
        @Size(
            min = BusinessConstants.NOME_MIN_LENGTH,
            max = BusinessConstants.NOME_MAX_LENGTH,
            message = "O nome deve ter entre 3 e 150 caracteres.")
        String nome,
    @NotBlank(message = "Informe o CPF.") @Cpf(message = "CPF inválido.") String cpf,
    @Size(
            max = BusinessConstants.RG_MAX_LENGTH,
            message = "O RG deve ter no máximo 30 caracteres.")
        String rg,
    @NotNull(message = "Informe a data de nascimento.")
        @PastOrPresent(message = "A data de nascimento não pode ser futura.")
        LocalDate dataNascimento,
    @Size(
            max = BusinessConstants.ENDERECO_MAX_LENGTH,
            message = "O endereço deve ter no máximo 300 caracteres.")
        String endereco,
    @NotBlank(message = "Informe o telefone.") @Telefone String telefone,
    @NotNull(message = "Informe o sexo.") Sexo sexo,
    @Email(message = "Informe um endereço de e-mail válido.")
        @Size(
            max = BusinessConstants.EMAIL_MAX_LENGTH,
            message = "O e-mail deve ter no máximo 150 caracteres.")
        String email,
    boolean passaPorMedico,
    @Size(
            max = BusinessConstants.DETALHES_CLINICOS_MAX_LENGTH,
            message = "Os detalhes médicos devem ter no máximo 500 caracteres.")
        String detalhesMedico,
    boolean tomaMedicacao,
    @Size(
            max = BusinessConstants.DETALHES_CLINICOS_MAX_LENGTH,
            message = "Os detalhes da medicação devem ter no máximo 500 caracteres.")
        String detalhesMedicacao,
    @NotNull(message = "Informe a escolaridade.") Escolaridade escolaridade,
    @NotBlank(message = "Descreva o motivo da consulta.")
        @Size(
            max = BusinessConstants.MOTIVO_CONSULTA_MAX_LENGTH,
            message = "O motivo da consulta deve ter no máximo 2000 caracteres.")
        String motivoConsulta,
    ResponsavelRequest responsavel,
    Integer versao) {}
