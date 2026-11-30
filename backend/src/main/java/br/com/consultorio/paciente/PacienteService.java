package br.com.consultorio.paciente;

import br.com.consultorio.anotacao.Anotacao;
import br.com.consultorio.anotacao.AnotacaoRepository;
import br.com.consultorio.common.exception.ConflitoException;
import br.com.consultorio.common.exception.ErroCampo;
import br.com.consultorio.common.exception.RecursoNaoEncontradoException;
import br.com.consultorio.common.exception.ValidacaoNegocioException;
import br.com.consultorio.common.util.CpfUtils;
import br.com.consultorio.common.util.IdadeUtils;
import br.com.consultorio.common.util.TelefoneUtils;
import br.com.consultorio.common.util.TextoUtils;
import br.com.consultorio.paciente.dto.PacienteRequest;
import br.com.consultorio.paciente.dto.PacienteResponse;
import br.com.consultorio.paciente.dto.PacienteResumoResponse;
import br.com.consultorio.paciente.dto.PacienteResumoRow;
import br.com.consultorio.profissional.Profissional;
import br.com.consultorio.profissional.ProfissionalRepository;
import br.com.consultorio.questionario.Questionario;
import br.com.consultorio.questionario.QuestionarioRepository;
import br.com.consultorio.responsavel.ResponsavelMapper;
import br.com.consultorio.responsavel.ResponsavelValidator;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Serviço de domínio responsável pelas operações e regras de negócio do cadastro de pacientes,
 * garantindo isolamento por profissional (tenant).
 */
@Service
public class PacienteService {

  private static final Logger LOGGER = LoggerFactory.getLogger(PacienteService.class);

  private final PacienteRepository pacienteRepository;
  private final ProfissionalRepository profissionalRepository;
  private final AnotacaoRepository anotacaoRepository;
  private final QuestionarioRepository questionarioRepository;
  private final PacienteMapper pacienteMapper;
  private final ResponsavelMapper responsavelMapper;
  private final ResponsavelValidator responsavelValidator;
  private final Clock clock;

  public PacienteService(
      PacienteRepository pacienteRepository,
      ProfissionalRepository profissionalRepository,
      AnotacaoRepository anotacaoRepository,
      QuestionarioRepository questionarioRepository,
      PacienteMapper pacienteMapper,
      ResponsavelMapper responsavelMapper,
      ResponsavelValidator responsavelValidator,
      Clock clock) {
    this.pacienteRepository = pacienteRepository;
    this.profissionalRepository = profissionalRepository;
    this.anotacaoRepository = anotacaoRepository;
    this.questionarioRepository = questionarioRepository;
    this.pacienteMapper = pacienteMapper;
    this.responsavelMapper = responsavelMapper;
    this.responsavelValidator = responsavelValidator;
    this.clock = clock;
  }

  /**
   * Lista os pacientes do profissional autenticado em formato resumido e paginado.
   *
   * @param profissionalId ID do profissional autenticado.
   * @param busca Termo opcional para filtragem por nome (case-insensitive e sem acentos).
   * @param pageable Configuração de paginação e ordenação.
   * @return Página de resumos de pacientes.
   */
  @Transactional(readOnly = true)
  public Page<PacienteResumoResponse> listar(
      UUID profissionalId, String busca, Pageable pageable) {
    Page<PacienteResumoRow> page;

    if (busca == null || busca.isBlank()) {
      page = pacienteRepository.findResumosByProfissionalId(profissionalId, pageable);
    } else {
      String termo = "%" + TextoUtils.normalizarParaBusca(busca) + "%";
      page =
          pacienteRepository.findResumosByProfissionalIdAndBusca(profissionalId, termo, pageable);
    }

    return page.map(pacienteMapper::toResumoResponse);
  }

  /**
   * Busca os dados completos de um paciente pertencente ao profissional autenticado, carregando
   * responsável, anotações e questionários sem problema de N+1.
   *
   * @param profissionalId ID do profissional autenticado.
   * @param pacienteId ID do paciente.
   * @return DTO completo do paciente.
   */
  @Transactional(readOnly = true)
  public PacienteResponse buscarPorId(UUID profissionalId, UUID pacienteId) {
    Paciente paciente =
        pacienteRepository
            .findWithResponsavelByIdAndProfissionalId(pacienteId, profissionalId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado."));

    List<Anotacao> anotacoes =
        anotacaoRepository.findByPacienteIdOrderByCriadaEmDesc(paciente.getId());
    List<Questionario> questionarios =
        questionarioRepository.findByPacienteIdOrderByAplicadoEmDesc(paciente.getId());

    return pacienteMapper.toResponse(paciente, anotacoes, questionarios);
  }

  /**
   * Cria um novo paciente aplicando normalização, unicidade de CPF por profissional, regras
   * clínicas e obrigatoriedade de responsável para menores de 18 anos.
   *
   * @param profissionalId ID do profissional autenticado.
   * @param request Dados do paciente.
   * @return Paciente criado no formato completo.
   */
  @Transactional
  public PacienteResponse criar(UUID profissionalId, PacienteRequest request) {
    Profissional profissional =
        profissionalRepository
            .findById(profissionalId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Profissional não encontrado."));

    String cpfNormalizado = CpfUtils.normalizar(request.cpf());
    if (pacienteRepository.existsByProfissionalIdAndCpf(profissionalId, cpfNormalizado)) {
      throw new ConflitoException("Já existe um paciente cadastrado com este CPF.");
    }

    boolean menorDeIdade = validarRegrasDeNegocio(request);

    String detalhesMedico =
        request.passaPorMedico() ? TextoUtils.trimToNull(request.detalhesMedico()) : null;
    String detalhesMedicacao =
        request.tomaMedicacao() ? TextoUtils.trimToNull(request.detalhesMedicacao()) : null;
    String emailNormalizado =
        TextoUtils.trimToNull(request.email()) != null
            ? request.email().trim().toLowerCase()
            : null;

    Paciente paciente =
        new Paciente(
            profissional,
            request.nome().trim(),
            cpfNormalizado,
            TextoUtils.trimToNull(request.rg()),
            request.dataNascimento(),
            TextoUtils.trimToNull(request.endereco()),
            TelefoneUtils.normalizar(request.telefone()),
            request.sexo(),
            emailNormalizado,
            request.passaPorMedico(),
            detalhesMedico,
            request.tomaMedicacao(),
            detalhesMedicacao,
            request.escolaridade(),
            request.motivoConsulta().trim(),
            Instant.now(clock));

    if (menorDeIdade) {
      paciente.definirResponsavel(responsavelMapper.toEntity(request.responsavel()));
    }

    Paciente salvo = pacienteRepository.save(paciente);
    LOGGER.info(
        "Paciente criado com sucesso pacienteId={} profissionalId={}",
        salvo.getId(),
        profissionalId);

    return pacienteMapper.toResponse(salvo, List.of(), List.of());
  }

  /**
   * Atualiza a ficha cadastral do paciente sem alterar anotações ou questionários existentes.
   * Utiliza controle de concorrência otimista (@Version).
   *
   * @param profissionalId ID do profissional autenticado.
   * @param pacienteId ID do paciente a atualizar.
   * @param request Novos dados da ficha.
   * @return Paciente atualizado no formato completo.
   */
  @Transactional
  public PacienteResponse atualizar(
      UUID profissionalId, UUID pacienteId, PacienteRequest request) {
    Paciente paciente =
        pacienteRepository
            .findWithResponsavelByIdAndProfissionalId(pacienteId, profissionalId)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado."));

    if (request.versao() != null && !request.versao().equals(paciente.getVersao())) {
      throw new ConflitoException(
          "O paciente foi alterado por outra operação. Recarregue os dados e tente novamente.");
    }

    String cpfNormalizado = CpfUtils.normalizar(request.cpf());
    if (pacienteRepository.existsByProfissionalIdAndCpfAndIdNot(
        profissionalId, cpfNormalizado, pacienteId)) {
      throw new ConflitoException("Já existe outro paciente cadastrado com este CPF.");
    }

    boolean menorDeIdade = validarRegrasDeNegocio(request);

    String detalhesMedico =
        request.passaPorMedico() ? TextoUtils.trimToNull(request.detalhesMedico()) : null;
    String detalhesMedicacao =
        request.tomaMedicacao() ? TextoUtils.trimToNull(request.detalhesMedicacao()) : null;
    String emailNormalizado =
        TextoUtils.trimToNull(request.email()) != null
            ? request.email().trim().toLowerCase()
            : null;

    paciente.atualizarFicha(
        request.nome().trim(),
        cpfNormalizado,
        TextoUtils.trimToNull(request.rg()),
        request.dataNascimento(),
        TextoUtils.trimToNull(request.endereco()),
        TelefoneUtils.normalizar(request.telefone()),
        request.sexo(),
        emailNormalizado,
        request.passaPorMedico(),
        detalhesMedico,
        request.tomaMedicacao(),
        detalhesMedicacao,
        request.escolaridade(),
        request.motivoConsulta().trim(),
        Instant.now(clock));

    if (menorDeIdade) {
      if (paciente.getResponsavel() != null) {
        responsavelMapper.atualizarEntity(paciente.getResponsavel(), request.responsavel());
      } else {
        paciente.definirResponsavel(responsavelMapper.toEntity(request.responsavel()));
      }
    } else {
      paciente.definirResponsavel(null);
    }

    Paciente salvo = pacienteRepository.saveAndFlush(paciente);
    LOGGER.info(
        "Ficha do paciente atualizada pacienteId={} profissionalId={}",
        salvo.getId(),
        profissionalId);

    List<Anotacao> anotacoes =
        anotacaoRepository.findByPacienteIdOrderByCriadaEmDesc(salvo.getId());
    List<Questionario> questionarios =
        questionarioRepository.findByPacienteIdOrderByAplicadoEmDesc(salvo.getId());

    return pacienteMapper.toResponse(salvo, anotacoes, questionarios);
  }

  private boolean validarRegrasDeNegocio(PacienteRequest request) {
    List<ErroCampo> erros = new ArrayList<>();

    if (request.tomaMedicacao()
        && (request.detalhesMedicacao() == null || request.detalhesMedicacao().isBlank())) {
      erros.add(
          new ErroCampo(
              "detalhesMedicacao",
              "Informe qual(is) medicação(ões) o paciente utiliza."));
    }

    boolean menorDeIdade = IdadeUtils.isMenorDeIdade(request.dataNascimento(), clock);
    if (menorDeIdade) {
      erros.addAll(responsavelValidator.validarParaMenor(request.responsavel()));
    }

    if (!erros.isEmpty()) {
      throw new ValidacaoNegocioException(erros);
    }

    return menorDeIdade;
  }
}
