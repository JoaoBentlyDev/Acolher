package br.com.consultorio.paciente;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.consultorio.anotacao.AnotacaoRepository;
import br.com.consultorio.auth.dto.LoginRequest;
import br.com.consultorio.common.constants.ApiConstants;
import br.com.consultorio.paciente.dto.PacienteRequest;
import br.com.consultorio.profissional.Profissional;
import br.com.consultorio.profissional.ProfissionalRepository;
import br.com.consultorio.questionario.QuestionarioRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PacienteControllerTest {

  @Autowired private MockMvc mockMvc;
  @Autowired private ObjectMapper objectMapper;
  @Autowired private ProfissionalRepository profissionalRepository;
  @Autowired private PacienteRepository pacienteRepository;
  @Autowired private AnotacaoRepository anotacaoRepository;
  @Autowired private QuestionarioRepository questionarioRepository;
  @Autowired private PasswordEncoder passwordEncoder;

  private String tokenProfissionalA;
  private String tokenProfissionalB;

  @BeforeEach
  void setUp() throws Exception {
    questionarioRepository.deleteAll();
    anotacaoRepository.deleteAll();
    pacienteRepository.deleteAll();
    profissionalRepository.deleteAll();

    profissionalRepository.save(
        new Profissional(
            "Dra. Ana",
            "ana@consultorio.com",
            passwordEncoder.encode("Senha@123"),
            Instant.now()));
    profissionalRepository.save(
        new Profissional(
            "Dr. Bruno",
            "bruno@consultorio.com",
            passwordEncoder.encode("Senha@123"),
            Instant.now()));

    tokenProfissionalA = autenticar("ana@consultorio.com", "Senha@123");
    tokenProfissionalB = autenticar("bruno@consultorio.com", "Senha@123");
  }

  @Test
  void deveRetornar401QuandoAcessarSemToken() throws Exception {
    mockMvc
        .perform(get(ApiConstants.PACIENTES_PATH))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.title").value("Não autenticado"));
  }

  @Test
  void deveRetornar401ComMensagemGenericaNoLoginInvalido() throws Exception {
    LoginRequest request = new LoginRequest("inexistente@consultorio.com", "errada");

    mockMvc
        .perform(
            post(ApiConstants.AUTH_LOGIN_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.detail").value("Credenciais inválidas"));
  }

  @Test
  void deveExecutarFluxoCompletoDePacienteAnotacoesIsolamentoEValidacao() throws Exception {
    PacienteRequest novoPaciente =
        new PacienteRequest(
            "Camila Ferreira Duarte",
            "529.982.247-25",
            "43.812.904-2",
            LocalDate.of(1993, 4, 18),
            "Rua das Acácias, 214",
            "(13) 99124-8830",
            Sexo.FEMININO,
            "camila@email.com",
            true,
            "Psiquiatra",
            true,
            "Escitalopram 10mg",
            Escolaridade.SUPERIOR_COMPLETO,
            "Ansiedade noturna",
            null,
            null);

    MvcResult createResult =
        mockMvc
            .perform(
                post(ApiConstants.PACIENTES_PATH)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenProfissionalA)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(novoPaciente)))
            .andExpect(status().isCreated())
            .andExpect(header().exists(HttpHeaders.LOCATION))
            .andExpect(jsonPath("$.cpf").value("52998224725"))
            .andExpect(jsonPath("$.telefone").value("13991248830"))
            .andExpect(jsonPath("$.menorDeIdade").value(false))
            .andReturn();

    String pacienteId =
        objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asText();

    // Outro profissional deve receber 404 (isolamento por tenant)
    mockMvc
        .perform(
            get(ApiConstants.PACIENTES_PATH + "/" + pacienteId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenProfissionalB))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.title").value("Recurso não encontrado"));

    // Busca sem acento no próprio tenant
    mockMvc
        .perform(
            get(ApiConstants.PACIENTES_PATH)
                .param("busca", "camila")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenProfissionalA))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content", hasSize(1)))
        .andExpect(jsonPath("$.content[0].nome").value("Camila Ferreira Duarte"));

    // Criar anotação e verificar no detalhe do paciente
    mockMvc
        .perform(
            post(ApiConstants.PACIENTES_PATH + "/" + pacienteId + "/anotacoes")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenProfissionalA)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"texto\":\"Primeira evolução clínica.\"}"))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.texto").value("Primeira evolução clínica."))
        .andExpect(jsonPath("$.criadaEm").exists());

    // Atualizar ficha sem alterar anotações
    PacienteRequest atualizacao =
        new PacienteRequest(
            "Camila Ferreira Duarte Silva",
            "529.982.247-25",
            "43.812.904-2",
            LocalDate.of(1993, 4, 18),
            "Rua Nova, 300",
            "(13) 99124-8830",
            Sexo.FEMININO,
            "camila@email.com",
            false,
            "Ignorado",
            false,
            "Ignorado",
            Escolaridade.POS_GRADUACAO,
            "Evolução positiva",
            null,
            0);

    mockMvc
        .perform(
            put(ApiConstants.PACIENTES_PATH + "/" + pacienteId)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenProfissionalA)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(atualizacao)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.nome").value("Camila Ferreira Duarte Silva"))
        .andExpect(jsonPath("$.detalhesMedico").doesNotExist())
        .andExpect(jsonPath("$.anotacoes", hasSize(1)));
  }

  @Test
  void deveRetornar400EmFormatoRfc7807QuandoDadosForemInvalidos() throws Exception {
    PacienteRequest invalido =
        new PacienteRequest(
            "",
            "111.111.111-11",
            null,
            LocalDate.of(1990, 1, 1),
            null,
            "123",
            Sexo.FEMININO,
            "email-invalido",
            false,
            null,
            false,
            null,
            Escolaridade.MEDIO_COMPLETO,
            "",
            null,
            null);

    mockMvc
        .perform(
            post(ApiConstants.PACIENTES_PATH)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenProfissionalA)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalido)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.title").value("Dados inválidos"))
        .andExpect(jsonPath("$.status").value(400))
        .andExpect(jsonPath("$.erros[*].campo", hasItem("cpf")))
        .andExpect(jsonPath("$.erros[*].campo", hasItem("telefone")));
  }

  @Test
  void deveRetornar404ParaPacienteInexistente() throws Exception {
    mockMvc
        .perform(
            get(ApiConstants.PACIENTES_PATH + "/" + UUID.randomUUID())
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + tokenProfissionalA))
        .andExpect(status().isNotFound());
  }

  private String autenticar(String email, String senha) throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                post(ApiConstants.AUTH_LOGIN_PATH)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(new LoginRequest(email, senha))))
            .andExpect(status().isOk())
            .andReturn();

    JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
    return body.get("token").asText();
  }
}
