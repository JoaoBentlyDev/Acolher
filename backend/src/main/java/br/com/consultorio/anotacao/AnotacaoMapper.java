package br.com.consultorio.anotacao;

import br.com.consultorio.anotacao.dto.AnotacaoResponse;
import org.springframework.stereotype.Component;

@Component
public class AnotacaoMapper {

  public AnotacaoResponse toResponse(Anotacao anotacao) {
    return new AnotacaoResponse(anotacao.getId(), anotacao.getTexto(), anotacao.getCriadaEm());
  }
}
