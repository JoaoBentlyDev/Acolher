package br.com.consultorio.questionario;

import br.com.consultorio.common.exception.RecursoNaoEncontradoException;
import br.com.consultorio.common.util.TextoUtils;
import br.com.consultorio.paciente.Paciente;
import br.com.consultorio.paciente.PacienteRepository;
import br.com.consultorio.questionario.dto.QuestionarioRequest;
import br.com.consultorio.questionario.dto.QuestionarioResponse;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço base para questionários aplicados a pacientes.
 * TODO: estrutura do questionário será definida em versão futura.
 */
@Service
public class QuestionarioService {

  private static final Logger LOGGER = LoggerFactory.getLogger(QuestionarioService.class);

  private final QuestionarioRepository questionarioRepository;
  private final PacienteRepository pacienteRepository;
  private final QuestionarioMapper questionarioMapper;
  private final Clock clock;

  public QuestionarioService(
      QuestionarioRepository questionarioRepository,
      PacienteRepository pacienteRepository,
      QuestionarioMapper questionarioMapper,
      Clock clock) {
    this.questionarioRepository = questionarioRepository;
    this.pacienteRepository = pacienteRepository;
    this.questionarioMapper = questionarioMapper;
    this.clock = clock;
  }

  /**
   * Lista os questionários aplicados a um paciente do profissional.
   *
   * @param profissionalId ID do profissional autenticado.
   * @param pacienteId ID do paciente.
   * @return Lista de questionários ordenados do mais recente ao mais antigo.
   */
  @Transactional(readOnly = true)
  public List<QuestionarioResponse> listarPorPaciente(UUID profissionalId, UUID pacienteId) {
    if (!pacienteRepository.existsByIdAndProfissionalId(pacienteId, profissionalId)) {
      throw new RecursoNaoEncontradoException("Paciente não encontrado.");
    }
    return questionarioRepository.findByPacienteIdOrderByAplicadoEmDesc(pacienteId).stream()
        .map(questionarioMapper::toResponse)
        .toList();
  }

  /**
   * Criação básica de registro de questionário.
   * TODO: estrutura do questionário será definida em versão futura.
   *
   * @param profissionalId ID do profissional autenticado.
   * @param pacienteId ID do paciente.
   * @param request Dados básicos do questionário.
   * @return Questionário criado.
   */
  @Transactional
  public QuestionarioResponse criar(
      UUID profissionalId, UUID pacienteId, QuestionarioRequest request) {
    Paciente paciente =
        pacienteRepository
            .findByIdAndProfissionalId(pacienteId, profissionalId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado."));

    Questionario questionario =
        new Questionario(
            paciente,
            request.titulo().trim(),
            Instant.now(clock),
            TextoUtils.trimToNull(request.conteudo()));

    Questionario salvo = questionarioRepository.save(questionario);
    LOGGER.info(
        "Questionário registrado questionarioId={} pacienteId={} profissionalId={}",
        salvo.getId(),
        pacienteId,
        profissionalId);
    return questionarioMapper.toResponse(salvo);
  }
}
