package br.com.consultorio.config;

import br.com.consultorio.anotacao.Anotacao;
import br.com.consultorio.anotacao.AnotacaoRepository;
import br.com.consultorio.paciente.Escolaridade;
import br.com.consultorio.paciente.Paciente;
import br.com.consultorio.paciente.PacienteRepository;
import br.com.consultorio.paciente.Sexo;
import br.com.consultorio.profissional.Profissional;
import br.com.consultorio.profissional.ProfissionalRepository;
import br.com.consultorio.responsavel.Responsavel;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carrega dados de exemplo apenas no perfil "dev": 1 profissional e os mesmos 8 pacientes do mock
 * do app (2 menores de idade com responsável, mais anotações). Todos os dados são fictícios.
 */
@Component
@Profile("dev")
public class DevDataSeeder implements ApplicationRunner {

  private static final String EMAIL_DEV = "mariana.albuquerque@consultorio.com";
  private static final String SENHA_DEV = "Senha@123";

  private final ProfissionalRepository profissionalRepository;
  private final PacienteRepository pacienteRepository;
  private final AnotacaoRepository anotacaoRepository;
  private final PasswordEncoder passwordEncoder;
  private final Clock clock;

  public DevDataSeeder(
      ProfissionalRepository profissionalRepository,
      PacienteRepository pacienteRepository,
      AnotacaoRepository anotacaoRepository,
      PasswordEncoder passwordEncoder,
      Clock clock) {
    this.profissionalRepository = profissionalRepository;
    this.pacienteRepository = pacienteRepository;
    this.anotacaoRepository = anotacaoRepository;
    this.passwordEncoder = passwordEncoder;
    this.clock = clock;
  }

  @Override
  @Transactional
  public void run(ApplicationArguments args) {
    if (profissionalRepository.count() > 0) {
      return;
    }

    Instant agora = Instant.now(clock);
    Profissional profissional =
        profissionalRepository.save(
            new Profissional(
                "Dra. Mariana Albuquerque", EMAIL_DEV, passwordEncoder.encode(SENHA_DEV), agora));

    Paciente paciente1 =
        criarPaciente(
            profissional,
            agora,
            "Camila Ferreira Duarte",
            "52998224725",
            "43.812.904-2",
            LocalDate.of(1993, 4, 18),
            "Rua das Acácias, 214, Apto 32, Boqueirão, Santos - SP, 11055-010",
            "13991248830",
            Sexo.FEMININO,
            "camila.duarte@email.com",
            true,
            "Psiquiatra — acompanhamento bimestral",
            true,
            "Escitalopram 10mg (manhã)",
            Escolaridade.SUPERIOR_COMPLETO,
            "Relata sobrecarga no ambiente corporativo, crises de ansiedade noturnas e dificuldade para manter rotina de sono.",
            null);
    adicionarAnotacao(
        paciente1,
        "Sessão inicial de acolhimento. Mapeamento dos principais gatilhos de estresse no trabalho e alinhamento dos objetivos terapêuticos.",
        "2026-11-11T15:30:00Z");
    adicionarAnotacao(
        paciente1,
        "Paciente demonstrou boa adesão às técnicas de respiração diafragmática antes de dormir. Reduziu o uso de telas no período noturno e relatou duas noites seguidas sem despertares.",
        "2026-11-18T15:40:00Z");

    Paciente paciente2 =
        criarPaciente(
            profissional,
            agora,
            "Lucas Henrique Monteiro",
            "12345678909",
            "58.401.219-X",
            LocalDate.of(2013, 7, 9),
            "Av. Presidente Costa e Silva, 890, Boqueirão, Praia Grande - SP, 11700-005",
            "13988421190",
            Sexo.MASCULINO,
            "lucas.monteiro@email.com",
            true,
            "Neuropediatra — avaliação de atenção e foco escolar",
            false,
            null,
            Escolaridade.FUNDAMENTAL_INCOMPLETO,
            "Dificuldade de concentração em sala de aula e resistência para interagir em atividades em grupo na escola.",
            new Responsavel(
            "Fernanda Cristina Monteiro",
            "13579246828",
            "32.918.440-1",
            LocalDate.of(1984, 2, 25),
            "Av. Presidente Costa e Silva, 890, Boqueirão, Praia Grande - SP, 11700-005",
            "13988421190",
            Sexo.FEMININO,
            "fernanda.monteiro@email.com"));
    adicionarAnotacao(
        paciente2,
        "Entrevista de anamnese realizada com a mãe. Combinada estratégia lúdica para aproximação nas próximas duas sessões.",
        "2026-11-19T14:00:00Z");

    Paciente paciente3 =
        criarPaciente(
            profissional,
            agora,
            "Rafael Augusto Nogueira",
            "98765432100",
            "39.204.511-7",
            LocalDate.of(1987, 11, 3),
            "Rua Pernambuco, 412, Guilhermina, Praia Grande - SP, 11701-520",
            "13997104421",
            Sexo.MASCULINO,
            "rafael.nogueira@email.com",
            false,
            null,
            false,
            null,
            Escolaridade.POS_GRADUACAO,
            "Busca autoconhecimento e estratégias para lidar com transição de carreira e tomada de decisões.",
            null);
    adicionarAnotacao(
        paciente3,
        "Exploramos valores pessoais ligados à autonomia profissional. Paciente trouxe plano estruturado para os próximos seis meses.",
        "2026-11-14T17:15:00Z");

    Paciente paciente4 =
        criarPaciente(
            profissional,
            agora,
            "Sofia Beatriz Almeida",
            "39053344705",
            "61.330.892-4",
            LocalDate.of(2018, 9, 21),
            "Rua Tiradentes, 105, Canto do Forte, Praia Grande - SP, 11700-750",
            "13996553028",
            Sexo.FEMININO,
            "familia.almeida@email.com",
            true,
            "Pediatra — acompanhamento de rotina",
            false,
            null,
            Escolaridade.FUNDAMENTAL_INCOMPLETO,
            "Medo intenso de dormir sozinha após mudança recente de residência e choro frequente na hora de ir para a escola.",
            new Responsavel(
            "Eduardo Almeida Rocha",
            "61428573909",
            "29.744.103-8",
            LocalDate.of(1986, 6, 14),
            "Rua Tiradentes, 105, Canto do Forte, Praia Grande - SP, 11700-750",
            "13996553028",
            Sexo.MASCULINO,
            "eduardo.rocha@email.com"));
    adicionarAnotacao(
        paciente4,
        "Sessão com desenho livre. Sofia expressou saudade da casa antiga e dos colegas anteriores. Orientação parental agendada.",
        "2026-11-20T10:30:00Z");

    Paciente paciente5 =
        criarPaciente(
            profissional,
            agora,
            "Helena Vasconcelos Prado",
            "45678912364",
            "25.918.302-9",
            LocalDate.of(1969, 1, 27),
            "Av. Marechal Mallet, 1240, Apto 81, Canto do Forte, Praia Grande - SP, 11700-400",
            "13981147752",
            Sexo.FEMININO,
            "helena.prado@email.com",
            true,
            "Cardiologista e endocrinologista",
            true,
            "Losartana 50mg e Levotiroxina 50mcg",
            Escolaridade.SUPERIOR_COMPLETO,
            "Elaboração de luto familiar e reorganização da rotina após aposentadoria recente.",
            null);

    Paciente paciente6 =
        criarPaciente(
            profissional,
            agora,
            "Gabriel Teixeira Barros",
            "74185296355",
            "49.112.670-3",
            LocalDate.of(2001, 5, 12),
            "Rua Guarani, 330, Tupi, Praia Grande - SP, 11703-210",
            "13992086194",
            Sexo.MASCULINO,
            "gabriel.barros@email.com",
            false,
            null,
            false,
            null,
            Escolaridade.SUPERIOR_INCOMPLETO,
            "Procrastinação acadêmica, insegurança em apresentações orais na faculdade e pressão por desempenho.",
            null);
    adicionarAnotacao(
        paciente6,
        "Trabalhamos reestruturação cognitiva sobre perfeccionismo. Definida meta pequena para iniciar o TCC esta semana.",
        "2026-11-17T19:00:00Z");

    Paciente paciente7 =
        criarPaciente(
            profissional,
            agora,
            "Beatriz Oliveira Santana",
            "85296374100",
            "46.509.821-5",
            LocalDate.of(1997, 10, 30),
            "Rua Espírito Santo, 518, Boqueirão, Praia Grande - SP, 11700-190",
            "13998310477",
            Sexo.FEMININO,
            "beatriz.santana@email.com",
            true,
            "Ginecologista — acompanhamento regular",
            false,
            null,
            Escolaridade.MEDIO_COMPLETO,
            "Conflitos recorrentes em relacionamentos interpessoais e dificuldade em estabelecer limites claros.",
            null);

    Paciente paciente8 =
        criarPaciente(
            profissional,
            agora,
            "Alex Martins Costa",
            "24681357928",
            "51.784.190-6",
            LocalDate.of(2004, 3, 8),
            "Av. Brasil, 775, Boqueirão, Praia Grande - SP, 11701-090",
            "13991772854",
            Sexo.OUTRO,
            "alex.costa@email.com",
            true,
            "Clínico geral — check-up anual",
            true,
            "Sertralina 50mg (manhã)",
            Escolaridade.SUPERIOR_INCOMPLETO,
            "Oscilações de humor, fadiga emocional e busca por fortalecimento da rede de apoio.",
            null);
    adicionarAnotacao(
        paciente8,
        "Boa evolução no reconhecimento de sinais precoces de esgotamento. Retorno mantido em frequência semanal.",
        "2026-11-21T16:20:00Z");
  }

  private Paciente criarPaciente(
      Profissional profissional,
      Instant criadoEm,
      String nome,
      String cpf,
      String rg,
      LocalDate dataNascimento,
      String endereco,
      String telefone,
      Sexo sexo,
      String email,
      boolean passaPorMedico,
      String detalhesMedico,
      boolean tomaMedicacao,
      String detalhesMedicacao,
      Escolaridade escolaridade,
      String motivoConsulta,
      Responsavel responsavel) {
    Paciente paciente =
        new Paciente(
            profissional,
            nome,
            cpf,
            rg,
            dataNascimento,
            endereco,
            telefone,
            sexo,
            email,
            passaPorMedico,
            detalhesMedico,
            tomaMedicacao,
            detalhesMedicacao,
            escolaridade,
            motivoConsulta,
            criadoEm);
    if (responsavel != null) {
      paciente.definirResponsavel(responsavel);
    }
    return pacienteRepository.save(paciente);
  }

  private void adicionarAnotacao(Paciente paciente, String texto, String criadaEmIso) {
    anotacaoRepository.save(new Anotacao(paciente, texto, Instant.parse(criadaEmIso)));
  }
}
