package br.com.consultorio.questionario;

import br.com.consultorio.questionario.dto.QuestionarioResponse;
import org.springframework.stereotype.Component;

@Component
public class QuestionarioMapper {

  public QuestionarioResponse toResponse(Questionario questionario) {
    return new QuestionarioResponse(
        questionario.getId(),
        questionario.getTitulo(),
        questionario.getAplicadoEm(),
        questionario.getConteudo());
  }
}
