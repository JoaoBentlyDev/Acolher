package br.com.consultorio.paciente;

import br.com.consultorio.anotacao.Anotacao;
import br.com.consultorio.anotacao.AnotacaoMapper;
import br.com.consultorio.common.util.IdadeUtils;
import br.com.consultorio.paciente.dto.PacienteResponse;
import br.com.consultorio.paciente.dto.PacienteResumoResponse;
import br.com.consultorio.paciente.dto.PacienteResumoRow;
import br.com.consultorio.questionario.Questionario;
import br.com.consultorio.questionario.QuestionarioMapper;
import br.com.consultorio.responsavel.ResponsavelMapper;
import java.time.Clock;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PacienteMapper {

  private final ResponsavelMapper responsavelMapper;
  private final AnotacaoMapper anotacaoMapper;
  private final QuestionarioMapper questionarioMapper;
  private final Clock clock;

  public PacienteMapper(
      ResponsavelMapper responsavelMapper,
      AnotacaoMapper anotacaoMapper,
      QuestionarioMapper questionarioMapper,
      Clock clock) {
    this.responsavelMapper = responsavelMapper;
    this.anotacaoMapper = anotacaoMapper;
    this.questionarioMapper = questionarioMapper;
    this.clock = clock;
  }

  public PacienteResumoResponse toResumoResponse(PacienteResumoRow row) {
    boolean menorDeIdade = IdadeUtils.isMenorDeIdade(row.dataNascimento(), clock);
    return new PacienteResumoResponse(
        row.id(), row.nome(), row.dataNascimento(), row.telefone(), row.sexo(), menorDeIdade);
  }

  public PacienteResponse toResponse(
      Paciente paciente, List<Anotacao> anotacoes, List<Questionario> questionarios) {
    boolean menorDeIdade = IdadeUtils.isMenorDeIdade(paciente.getDataNascimento(), clock);

    return new PacienteResponse(
        paciente.getId(),
        paciente.getNome(),
        paciente.getCpf(),
        paciente.getRg(),
        paciente.getDataNascimento(),
        menorDeIdade,
        paciente.getEndereco(),
        paciente.getTelefone(),
        paciente.getSexo(),
        paciente.getEmail(),
        paciente.isPassaPorMedico(),
        paciente.getDetalhesMedico(),
        paciente.isTomaMedicacao(),
        paciente.getDetalhesMedicacao(),
        paciente.getEscolaridade(),
        paciente.getMotivoConsulta(),
        responsavelMapper.toResponse(paciente.getResponsavel()),
        anotacoes.stream().map(anotacaoMapper::toResponse).toList(),
        questionarios.stream().map(questionarioMapper::toResponse).toList(),
        paciente.getVersao());
  }
}
