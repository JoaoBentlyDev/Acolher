package br.com.consultorio.responsavel;

import br.com.consultorio.common.constants.BusinessConstants;
import br.com.consultorio.paciente.Paciente;
import br.com.consultorio.paciente.Sexo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "responsavel")
public class Responsavel {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "paciente_id", nullable = false, unique = true)
  private Paciente paciente;

  @Column(name = "nome", nullable = false, length = BusinessConstants.NOME_MAX_LENGTH)
  private String nome;

  @Column(name = "cpf", nullable = false, length = BusinessConstants.CPF_DIGITOS)
  private String cpf;

  @Column(name = "rg", nullable = false, length = BusinessConstants.RG_MAX_LENGTH)
  private String rg;

  @Column(name = "data_nascimento", nullable = false)
  private LocalDate dataNascimento;

  @Column(name = "endereco", nullable = false, length = BusinessConstants.ENDERECO_MAX_LENGTH)
  private String endereco;

  @Column(name = "telefone", nullable = false, length = BusinessConstants.TELEFONE_MAX_DIGITOS)
  private String telefone;

  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.VARCHAR)
  @Column(name = "sexo", nullable = false, length = 20)
  private Sexo sexo;

  @Column(name = "email", nullable = false, length = BusinessConstants.EMAIL_MAX_LENGTH)
  private String email;

  protected Responsavel() {}

  public Responsavel(
      String nome,
      String cpf,
      String rg,
      LocalDate dataNascimento,
      String endereco,
      String telefone,
      Sexo sexo,
      String email) {
    this.nome = nome;
    this.cpf = cpf;
    this.rg = rg;
    this.dataNascimento = dataNascimento;
    this.endereco = endereco;
    this.telefone = telefone;
    this.sexo = sexo;
    this.email = email;
  }

  public void atualizarDados(
      String nome,
      String cpf,
      String rg,
      LocalDate dataNascimento,
      String endereco,
      String telefone,
      Sexo sexo,
      String email) {
    this.nome = nome;
    this.cpf = cpf;
    this.rg = rg;
    this.dataNascimento = dataNascimento;
    this.endereco = endereco;
    this.telefone = telefone;
    this.sexo = sexo;
    this.email = email;
  }

  public void vincularPaciente(Paciente paciente) {
    this.paciente = paciente;
  }

  public UUID getId() {
    return id;
  }

  public Paciente getPaciente() {
    return paciente;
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
}
