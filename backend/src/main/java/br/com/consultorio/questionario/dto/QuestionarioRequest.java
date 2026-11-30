package br.com.consultorio.questionario.dto;

import br.com.consultorio.common.constants.BusinessConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// TODO: estrutura do questionário será definida em versão futura
public record QuestionarioRequest(
    @NotBlank(message = "Informe o título do questionário.")
        @Size(
            max = BusinessConstants.QUESTIONARIO_TITULO_MAX_LENGTH,
            message = "O título do questionário deve ter no máximo 200 caracteres.")
        String titulo,
    @Size(
            max = BusinessConstants.QUESTIONARIO_CONTEUDO_MAX_LENGTH,
            message = "O conteúdo do questionário excede o tamanho máximo permitido.")
        String conteudo) {}
