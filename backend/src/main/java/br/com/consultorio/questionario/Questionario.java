package br.com.consultorio.questionario;

import br.com.consultorio.common.constants.BusinessConstants;
import br.com.consultorio.paciente.Paciente;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "questionario")
public class Questionario {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "paciente_id", nullable = false)
  private Paciente paciente;

  @Column(
      name = "titulo",
      nullable = false,
      length = BusinessConstants.QUESTIONARIO_TITULO_MAX_LENGTH)
  private String titulo;

  @Column(name = "aplicado_em", nullable = false)
  private Instant aplicadoEm;

  @Column(name = "conteudo", columnDefinition = "TEXT")
  private String conteudo;

  protected Questionario() {}

  public Questionario(Paciente paciente, String titulo, Instant aplicadoEm, String conteudo) {
    this.paciente = paciente;
    this.titulo = titulo;
    this.aplicadoEm = aplicadoEm;
    this.conteudo = conteudo;
  }

  public UUID getId() {
    return id;
  }

  public Paciente getPaciente() {
    return paciente;
  }

  public String getTitulo() {
    return titulo;
  }

  public Instant getAplicadoEm() {
    return aplicadoEm;
  }

  public String getConteudo() {
    return conteudo;
  }
}
