package br.com.consultorio.paciente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.consultorio.anotacao.AnotacaoMapper;
import br.com.consultorio.anotacao.AnotacaoRepository;
import br.com.consultorio.common.exception.ConflitoException;
import br.com.consultorio.common.exception.RecursoNaoEncontradoException;
import br.com.consultorio.common.exception.ValidacaoNegocioException;
import br.com.consultorio.paciente.dto.PacienteRequest;
import br.com.consultorio.paciente.dto.PacienteResponse;
import br.com.consultorio.profissional.Profissional;
import br.com.consultorio.profissional.ProfissionalRepository;
import br.com.consultorio.questionario.QuestionarioMapper;
import br.com.consultorio.questionario.QuestionarioRepository;
import br.com.consultorio.responsavel.Responsavel;
import br.com.consultorio.responsavel.ResponsavelMapper;
import br.com.consultorio.responsavel.ResponsavelValidator;
import br.com.consultorio.responsavel.dto.ResponsavelRequest;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PacienteServiceTest {

  private final Clock clockFixo = Clock.fixed(Instant.parse("2026-11-30T12:00:00Z"), ZoneOffset.UTC);

  @Mock private PacienteRepository pacienteRepository;
  @Mock private ProfissionalRepository profissionalRepository;
  @Mock private AnotacaoRepository anotacaoRepository;
  @Mock private QuestionarioRepository questionarioRepository;

  private PacienteService pacienteService;

  @BeforeEach
  void setUp() {
    ResponsavelMapper responsavelMapper = new ResponsavelMapper();
    PacienteMapper pacienteMapper =
        new PacienteMapper(
            responsavelMapper, new AnotacaoMapper(), new QuestionarioMapper(), clockFixo);
    ResponsavelValidator responsavelValidator = new ResponsavelValidator(clockFixo);

    pacienteService =
        new PacienteService(
            pacienteRepository,
            profissionalRepository,
            anotacaoRepository,
            questionarioRepository,
            pacienteMapper,
            responsavelMapper,
            responsavelValidator,
            clockFixo);
  }

  @Test
  void deveCriarPacienteAdultoIgnorandoResponsavelEDescartandoDetalhesInativos() {
    UUID profissionalId = UUID.randomUUID();
    Profissional profissional =
        new Profissional("Dra. Teste", "dra@test.com", "hash", Instant.now(clockFixo));

    when(profissionalRepository.findById(profissionalId)).thenReturn(Optional.of(profissional));
    when(pacienteRepository.existsByProfissionalIdAndCpf(profissionalId, "52998224725"))
        .thenReturn(false);
    when(pacienteRepository.save(any(Paciente.class))).thenAnswer(inv -> inv.getArgument(0));

    PacienteRequest request =
        new PacienteRequest(
            "Camila Duarte",
            "529.982.247-25",
            "12.345.678-9",
            LocalDate.of(1993, 4, 18),
            "Rua A, 100",
            "(13) 99124-8830",
            Sexo.FEMININO,
            "camila@email.com",
            false,
            "Deve ser descartado",
            false,
            "Também deve ser descartado",
            Escolaridade.SUPERIOR_COMPLETO,
            "Ansiedade",
            new ResponsavelRequest(
                "Ignorado", "000", "", null, "", "", null, "invalido"),
            null);

    PacienteResponse response = pacienteService.criar(profissionalId, request);

    assertThat(response.cpf()).isEqualTo("52998224725");
    assertThat(response.telefone()).isEqualTo("13991248830");
    assertThat(response.menorDeIdade()).isFalse();
    assertThat(response.responsavel()).isNull();
    assertThat(response.detalhesMedico()).isNull();
    assertThat(response.detalhesMedicacao()).isNull();
  }

  @Test
  void deveFalharAoCriarMenorSemResponsavel() {
    UUID profissionalId = UUID.randomUUID();
    Profissional profissional =
        new Profissional("Dra. Teste", "dra@test.com", "hash", Instant.now(clockFixo));

    when(profissionalRepository.findById(profissionalId)).thenReturn(Optional.of(profissional));
    when(pacienteRepository.existsByProfissionalIdAndCpf(profissionalId, "12345678909"))
        .thenReturn(false);

    PacienteRequest request =
        new PacienteRequest(
            "Lucas Monteiro",
            "123.456.789-09",
            "58.401.219-X",
            LocalDate.of(2013, 7, 9),
            "Av. Costa e Silva, 890",
            "(13) 98842-1190",
            Sexo.MASCULINO,
            "lucas@email.com",
            false,
            null,
            false,
            null,
            Escolaridade.FUNDAMENTAL_INCOMPLETO,
            "Dificuldade escolar",
            null,
            null);

    assertThatThrownBy(() -> pacienteService.criar(profissionalId, request))
        .isInstanceOf(ValidacaoNegocioException.class)
        .satisfies(
            ex -> {
              ValidacaoNegocioException vne = (ValidacaoNegocioException) ex;
              assertThat(vne.getErros()).extracting("campo").contains("responsavel");
            });
  }

  @Test
  void deveFalharQuandoTomaMedicacaoSemInformarDetalhes() {
    UUID profissionalId = UUID.randomUUID();
    Profissional profissional =
        new Profissional("Dra. Teste", "dra@test.com", "hash", Instant.now(clockFixo));

    when(profissionalRepository.findById(profissionalId)).thenReturn(Optional.of(profissional));
    when(pacienteRepository.existsByProfissionalIdAndCpf(profissionalId, "52998224725"))
        .thenReturn(false);

    PacienteRequest request =
        new PacienteRequest(
            "Camila Duarte",
            "52998224725",
            null,
            LocalDate.of(1993, 4, 18),
            null,
            "13991248830",
            Sexo.FEMININO,
            null,
            false,
            null,
            true,
            "   ",
            Escolaridade.SUPERIOR_COMPLETO,
            "Ansiedade",
            null,
            null);

    assertThatThrownBy(() -> pacienteService.criar(profissionalId, request))
        .isInstanceOf(ValidacaoNegocioException.class)
        .satisfies(
            ex -> {
              ValidacaoNegocioException vne = (ValidacaoNegocioException) ex;
              assertThat(vne.getErros()).extracting("campo").contains("detalhesMedicacao");
            });
  }

  @Test
  void deveRetornarConflitoQuandoCpfJaCadastradoParaOMesmoProfissional() {
    UUID profissionalId = UUID.randomUUID();
    Profissional profissional =
        new Profissional("Dra. Teste", "dra@test.com", "hash", Instant.now(clockFixo));

    when(profissionalRepository.findById(profissionalId)).thenReturn(Optional.of(profissional));
    when(pacienteRepository.existsByProfissionalIdAndCpf(profissionalId, "52998224725"))
        .thenReturn(true);

    PacienteRequest request =
        new PacienteRequest(
            "Camila Duarte",
            "529.982.247-25",
            null,
            LocalDate.of(1993, 4, 18),
            null,
            "13991248830",
            Sexo.FEMININO,
            null,
            false,
            null,
            false,
            null,
            Escolaridade.SUPERIOR_COMPLETO,
            "Ansiedade",
            null,
            null);

    assertThatThrownBy(() -> pacienteService.criar(profissionalId, request))
        .isInstanceOf(ConflitoException.class);
  }

  @Test
  void deveRemoverResponsavelQuandoPacientePassaASerMaiorDeIdadeNaAtualizacao() {
    UUID profissionalId = UUID.randomUUID();
    UUID pacienteId = UUID.randomUUID();
    Profissional profissional =
        new Profissional("Dra. Teste", "dra@test.com", "hash", Instant.now(clockFixo));

    Paciente existente =
        new Paciente(
            profissional,
            "Lucas Monteiro",
            "12345678909",
            "58.401.219-X",
            LocalDate.of(2013, 7, 9),
            "Rua A",
            "13988421190",
            Sexo.MASCULINO,
            "lucas@email.com",
            false,
            null,
            false,
            null,
            Escolaridade.FUNDAMENTAL_INCOMPLETO,
            "Queixa",
            Instant.now(clockFixo));
    existente.definirResponsavel(
        new Responsavel(
            "Fernanda Monteiro",
            "13579246828",
            "32.918.440-1",
            LocalDate.of(1984, 2, 25),
            "Rua A",
            "13988421190",
            Sexo.FEMININO,
            "fernanda@email.com"));

    when(pacienteRepository.findWithResponsavelByIdAndProfissionalId(pacienteId, profissionalId))
        .thenReturn(Optional.of(existente));
    when(pacienteRepository.existsByProfissionalIdAndCpfAndIdNot(
            profissionalId, "12345678909", pacienteId))
        .thenReturn(false);
    when(pacienteRepository.saveAndFlush(any(Paciente.class)))
        .thenAnswer(inv -> inv.getArgument(0));
    when(anotacaoRepository.findByPacienteIdOrderByCriadaEmDesc(any())).thenReturn(List.of());
    when(questionarioRepository.findByPacienteIdOrderByAplicadoEmDesc(any()))
        .thenReturn(List.of());

    PacienteRequest atualizacaoMaior =
        new PacienteRequest(
            "Lucas Monteiro",
            "12345678909",
            "58.401.219-X",
            LocalDate.of(2005, 7, 9),
            "Rua A",
            "13988421190",
            Sexo.MASCULINO,
            "lucas@email.com",
            false,
            null,
            false,
            null,
            Escolaridade.SUPERIOR_INCOMPLETO,
            "Queixa atualizada",
            null,
            0);

    PacienteResponse response =
        pacienteService.atualizar(profissionalId, pacienteId, atualizacaoMaior);

    assertThat(response.menorDeIdade()).isFalse();
    assertThat(response.responsavel()).isNull();
    verify(pacienteRepository).saveAndFlush(existente);
  }

  @Test
  void deveLancar404AoBuscarPacienteDeOutroProfissional() {
    UUID profissionalId = UUID.randomUUID();
    UUID pacienteId = UUID.randomUUID();

    when(pacienteRepository.findWithResponsavelByIdAndProfissionalId(pacienteId, profissionalId))
        .thenReturn(Optional.empty());

    assertThatThrownBy(() -> pacienteService.buscarPorId(profissionalId, pacienteId))
        .isInstanceOf(RecursoNaoEncontradoException.class);
  }
}
