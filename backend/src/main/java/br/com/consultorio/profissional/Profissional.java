package br.com.consultorio.profissional;

import br.com.consultorio.common.constants.BusinessConstants;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "profissional")
public class Profissional {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(name = "nome", nullable = false, length = BusinessConstants.NOME_MAX_LENGTH)
  private String nome;

  @Column(
      name = "email",
      nullable = false,
      unique = true,
      length = BusinessConstants.EMAIL_MAX_LENGTH)
  private String email;

  @Column(name = "senha_hash", nullable = false)
  private String senhaHash;

  @Column(name = "criado_em", nullable = false)
  private Instant criadoEm;

  protected Profissional() {}

  public Profissional(String nome, String email, String senhaHash, Instant criadoEm) {
    this.nome = nome;
    this.email = email;
    this.senhaHash = senhaHash;
    this.criadoEm = criadoEm;
  }

  public UUID getId() {
    return id;
  }

  public String getNome() {
    return nome;
  }

  public String getEmail() {
    return email;
  }

  public String getSenhaHash() {
    return senhaHash;
  }

  public Instant getCriadoEm() {
    return criadoEm;
  }
}
