package br.com.consultorio.anotacao;

import br.com.consultorio.anotacao.dto.AnotacaoRequest;
import br.com.consultorio.anotacao.dto.AnotacaoResponse;
import br.com.consultorio.common.exception.RecursoNaoEncontradoException;
import br.com.consultorio.common.exception.ValidacaoNegocioException;
import br.com.consultorio.config.AppProperties;
import br.com.consultorio.paciente.Paciente;
import br.com.consultorio.paciente.PacienteRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Serviço responsável pela criação e consulta imutável de anotações clínicas do prontuário. */
@Service
public class AnotacaoService {

  private static final Logger LOGGER = LoggerFactory.getLogger(AnotacaoService.class);

  private final AnotacaoRepository anotacaoRepository;
  private final PacienteRepository pacienteRepository;
  private final AnotacaoMapper anotacaoMapper;
  private final AppProperties appProperties;
  private final Clock clock;

  public AnotacaoService(
      AnotacaoRepository anotacaoRepository,
      PacienteRepository pacienteRepository,
      AnotacaoMapper anotacaoMapper,
      AppProperties appProperties,
      Clock clock) {
    this.anotacaoRepository = anotacaoRepository;
    this.pacienteRepository = pacienteRepository;
    this.anotacaoMapper = anotacaoMapper;
    this.appProperties = appProperties;
    this.clock = clock;
  }

  /**
   * Lista todas as anotações de um paciente do profissional, da mais recente para a mais antiga.
   *
   * @param profissionalId ID do profissional autenticado.
   * @param pacienteId ID do paciente.
   * @return Lista de anotações ordenadas decrescentemente por data de criação.
   */
  @Transactional(readOnly = true)
  public List<AnotacaoResponse> listarPorPaciente(UUID profissionalId, UUID pacienteId) {
    garantirPacientePertenceAoProfissional(profissionalId, pacienteId);
    return anotacaoRepository.findByPacienteIdOrderByCriadaEmDesc(pacienteId).stream()
        .map(anotacaoMapper::toResponse)
        .toList();
  }

  /**
   * Registra uma nova anotação com timestamp UTC definido exclusivamente pelo servidor.
   *
   * @param profissionalId ID do profissional autenticado.
   * @param pacienteId ID do paciente.
   * @param request Texto da anotação.
   * @return Anotação criada.
   */
  @Transactional
  public AnotacaoResponse criar(
      UUID profissionalId, UUID pacienteId, AnotacaoRequest request) {
    Paciente paciente =
        pacienteRepository
            .findByIdAndProfissionalId(pacienteId, profissionalId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado."));

    String textoLimpo = request.texto() != null ? request.texto().trim() : "";
    int tamanhoMaximo =
        appProperties.anotacao() != null ? appProperties.anotacao().tamanhoMaximo() : 5000;

    if (textoLimpo.isEmpty()) {
      throw new ValidacaoNegocioException("texto", "O texto da anotação é obrigatório.");
    }
    if (textoLimpo.length() > tamanhoMaximo) {
      throw new ValidacaoNegocioException(
          "texto",
          "O texto da anotação deve ter no máximo " + tamanhoMaximo + " caracteres.");
    }

    Anotacao anotacao = new Anotacao(paciente, textoLimpo, Instant.now(clock));
    Anotacao salva = anotacaoRepository.save(anotacao);
    LOGGER.info(
        "Anotação registrada anotacaoId={} pacienteId={} profissionalId={}",
        salva.getId(),
        pacienteId,
        profissionalId);
    return anotacaoMapper.toResponse(salva);
  }

  private void garantirPacientePertenceAoProfissional(UUID profissionalId, UUID pacienteId) {
    if (!pacienteRepository.existsByIdAndProfissionalId(pacienteId, profissionalId)) {
      throw new RecursoNaoEncontradoException("Paciente não encontrado.");
    }
  }
}
