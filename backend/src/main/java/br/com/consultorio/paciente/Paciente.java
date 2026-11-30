package br.com.consultorio.paciente;

import br.com.consultorio.anotacao.Anotacao;
import br.com.consultorio.common.constants.BusinessConstants;
import br.com.consultorio.profissional.Profissional;
import br.com.consultorio.questionario.Questionario;
import br.com.consultorio.responsavel.Responsavel;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "paciente")
public class Paciente {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "profissional_id", nullable = false)
  private Profissional profissional;

  @Column(name = "nome", nullable = false, length = BusinessConstants.NOME_MAX_LENGTH)
  private String nome;

  @Column(name = "cpf", nullable = false, length = BusinessConstants.CPF_DIGITOS)
  private String cpf;

  @Column(name = "rg", length = BusinessConstants.RG_MAX_LENGTH)
  private String rg;

  @Column(name = "data_nascimento", nullable = false)
  private LocalDate dataNascimento;

  @Column(name = "endereco", length = BusinessConstants.ENDERECO_MAX_LENGTH)
  private String endereco;

  @Column(name = "telefone", nullable = false, length = BusinessConstants.TELEFONE_MAX_DIGITOS)
  private String telefone;

  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.VARCHAR)
  @Column(name = "sexo", nullable = false, length = 20)
  private Sexo sexo;

  @Column(name = "email", length = BusinessConstants.EMAIL_MAX_LENGTH)
  private String email;

  @Column(name = "passa_por_medico", nullable = false)
  private boolean passaPorMedico;

  @Column(
      name = "detalhes_medico",
      length = BusinessConstants.DETALHES_CLINICOS_MAX_LENGTH)
  private String detalhesMedico;

  @Column(name = "toma_medicacao", nullable = false)
  private boolean tomaMedicacao;

  @Column(
      name = "detalhes_medicacao",
      length = BusinessConstants.DETALHES_CLINICOS_MAX_LENGTH)
  private String detalhesMedicacao;

  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.VARCHAR)
  @Column(name = "escolaridade", nullable = false, length = 40)
  private Escolaridade escolaridade;

  @Column(name = "motivo_consulta", nullable = false, columnDefinition = "TEXT")
  private String motivoConsulta;

  @OneToOne(
      mappedBy = "paciente",
      cascade = CascadeType.ALL,
      orphanRemoval = true,
      fetch = FetchType.LAZY)
  private Responsavel responsavel;

  @OneToMany(mappedBy = "paciente", fetch = FetchType.LAZY)
  private List<Anotacao> anotacoes = new ArrayList<>();

  @OneToMany(mappedBy = "paciente", fetch = FetchType.LAZY)
  private List<Questionario> questionarios = new ArrayList<>();

  @Column(name = "criado_em", nullable = false)
  private Instant criadoEm;

  @Column(name = "atualizado_em", nullable = false)
  private Instant atualizadoEm;

  @Version
  @Column(name = "versao", nullable = false)
  private Integer versao = 0;

  protected Paciente() {}

  public Paciente(
      Profissional profissional,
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
      Instant criadoEm) {
    this.profissional = profissional;
    this.nome = nome;
    this.cpf = cpf;
    this.rg = rg;
    this.dataNascimento = dataNascimento;
    this.endereco = endereco;
    this.telefone = telefone;
    this.sexo = sexo;
    this.email = email;
    this.passaPorMedico = passaPorMedico;
    this.detalhesMedico = detalhesMedico;
    this.tomaMedicacao = tomaMedicacao;
    this.detalhesMedicacao = detalhesMedicacao;
    this.escolaridade = escolaridade;
    this.motivoConsulta = motivoConsulta;
    this.criadoEm = criadoEm;
    this.atualizadoEm = criadoEm;
  }

  public void atualizarFicha(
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
      Instant atualizadoEm) {
    this.nome = nome;
    this.cpf = cpf;
    this.rg = rg;
    this.dataNascimento = dataNascimento;
    this.endereco = endereco;
    this.telefone = telefone;
    this.sexo = sexo;
    this.email = email;
    this.passaPorMedico = passaPorMedico;
    this.detalhesMedico = detalhesMedico;
    this.tomaMedicacao = tomaMedicacao;
    this.detalhesMedicacao = detalhesMedicacao;
    this.escolaridade = escolaridade;
    this.motivoConsulta = motivoConsulta;
    this.atualizadoEm = atualizadoEm;
  }

  public void definirResponsavel(Responsavel novoResponsavel) {
    if (novoResponsavel == null) {
      if (this.responsavel != null) {
        this.responsavel.vincularPaciente(null);
      }
      this.responsavel = null;
      return;
    }
    novoResponsavel.vincularPaciente(this);
    this.responsavel = novoResponsavel;
  }

  public UUID getId() {
    return id;
  }

  public Profissional getProfissional() {
    return profissional;
  }

  public String getNome() {
    return nome;
  }

  public String getCpf() {
    return cpf;
  }

  public String getRg() {
    return rg;
  }

  public LocalDate getDataNascimento() {
    return dataNascimento;
  }

  public String getEndereco() {
    return endereco;
  }

  public String getTelefone() {
    return telefone;
  }

  public Sexo getSexo() {
    return sexo;
  }

  public String getEmail() {
    return email;
  }

  public boolean isPassaPorMedico() {
    return passaPorMedico;
  }

  public String getDetalhesMedico() {
    return detalhesMedico;
  }

  public boolean isTomaMedicacao() {
    return tomaMedicacao;
  }

  public String getDetalhesMedicacao() {
    return detalhesMedicacao;
  }

  public Escolaridade getEscolaridade() {
    return escolaridade;
  }

  public String getMotivoConsulta() {
    return motivoConsulta;
  }

  public Responsavel getResponsavel() {
    return responsavel;
  }

  public List<Anotacao> getAnotacoes() {
    return Collections.unmodifiableList(anotacoes);
  }

  public List<Questionario> getQuestionarios() {
    return Collections.unmodifiableList(questionarios);
  }

  public Instant getCriadoEm() {
    return criadoEm;
  }

  public Instant getAtualizadoEm() {
    return atualizadoEm;
  }

  public Integer getVersao() {
    return versao;
  }
}
